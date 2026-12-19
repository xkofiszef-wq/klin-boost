package klinboost;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import com.mojang.blaze3d.vertex.PoseStack;
import net.caffeinemc.mods.sodium.api.math.MatrixHelper;
import net.caffeinemc.mods.sodium.api.texture.SpriteUtil;
import net.caffeinemc.mods.sodium.api.util.ColorARGB;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.caffeinemc.mods.sodium.api.vertex.format.common.EntityVertex;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView;
import net.caffeinemc.mods.sodium.client.render.immediate.model.BakedModelEncoder;
import klinboost.mixin.PoseAccessor;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.lwjgl.system.MemoryStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * A held sword is a flat item model of a few hundred small quads, and each quad is a record pointing at four separate
 * vectors. Sodium writes them one quad at a time, so with a crowd the CPU mostly waits for memory. The first few
 * times a quad list is drawn it is copied into flat arrays; from then on its vertices are written from those arrays,
 * many quads per push, with the same math Sodium uses (same output). Render thread only.
 */
public final class ItemMeshes {
	private static final class Mesh {
		final BakedQuad last; // with the first quad (the key) and the count: tells this model from another
		final int quads;
		final float[] pos; // x, y, z per vertex
		final float[] uv; // u, v per vertex
		final int[] normal, tint, light; // per quad
		final TextureAtlasSprite[] sprites; // distinct sprites, for Sodium's animated texture tracking

		Mesh(List<BakedQuad> list) {
			this.quads = list.size();
			this.last = list.get(this.quads - 1);
			this.pos = new float[this.quads * 12];
			this.uv = new float[this.quads * 8];
			this.normal = new int[this.quads];
			this.tint = new int[this.quads];
			this.light = new int[this.quads];
			List<TextureAtlasSprite> sprites = new ArrayList<>(1);
			for (int q = 0; q < this.quads; q++) {
				BakedQuad quad = list.get(q);
				ModelQuadView view = (ModelQuadView) (Object) quad;
				for (int i = 0; i < 4; i++) {
					this.pos[q * 12 + i * 3] = view.getX(i);
					this.pos[q * 12 + i * 3 + 1] = view.getY(i);
					this.pos[q * 12 + i * 3 + 2] = view.getZ(i);
					this.uv[q * 8 + i * 2] = view.getTexU(i);
					this.uv[q * 8 + i * 2 + 1] = view.getTexV(i);
				}
				// all four vertices of a baked item quad share these
				this.normal[q] = view.getAccurateNormal(0);
				this.tint[q] = quad.isTinted() ? quad.tintIndex() : -1;
				this.light[q] = view.getMaxLightQuad(0);
				if (quad.sprite() != null && !sprites.contains(quad.sprite())) {
					sprites.add(quad.sprite());
				}
			}
			this.sprites = sprites.toArray(new TextureAtlasSprite[0]);
		}
	}

	private static final int BUILD_AFTER = 3, MAX_LISTS = 4096, BATCH = 64;
	// keyed by the first quad: the game refills one reused list per item layer every frame, so the list itself says
	// nothing, but the quads are the baked model's own objects
	private static final IdentityHashMap<BakedQuad, Object> MESHES = new IdentityHashMap<>();
	private static boolean announced;

	private ItemMeshes() {
	}

	/** Returns false when the list is not cached (yet) and Sodium should draw it as usual. */
	public static boolean render(PoseStack.Pose pose, VertexBufferWriter writer, List<BakedQuad> list, int[] tints, int light, int overlay) {
		if (!Stacks.onRenderThread() || BakedModelEncoder.shouldMultiplyAlpha()) {
			return false; // the alpha multiplying platforms (NeoForge) keep Sodium's own path
		}
		int size = list.size();
		if (size == 0) {
			return false;
		}
		BakedQuad first = list.get(0);
		Object o = MESHES.get(first);
		Mesh mesh;
		if (o instanceof Mesh m && m.quads == size && m.last == list.get(size - 1)) {
			mesh = m;
		} else if (o instanceof Mesh) {
			return false; // another model starting with the same quad; rare, drawn the usual way
		} else {
			// quads built fresh every frame (some mods do that) are seen once and never copied
			int seen = o == null ? 1 : (Integer) o + 1;
			if (seen < BUILD_AFTER) {
				if (MESHES.size() >= MAX_LISTS) {
					// shortcut: drops everything, also lists of a past resource reload; fine while it rarely fills
					MESHES.clear();
				}
				MESHES.put(first, seen);
				return false;
			}
			mesh = new Mesh(list);
			MESHES.put(first, mesh);
			if (Poses.DEBUG && !announced) {
				announced = true;
				System.out.println("KLINBOOST mesh active"); // proof in the game log that the patch is wired
			}
		}
		write(mesh, pose, writer, tints, light, overlay);
		return true;
	}

	private static void write(Mesh mesh, PoseStack.Pose pose, VertexBufferWriter writer, int[] tints, int light, int overlay) {
		Matrix4f m = pose.pose();
		Matrix3f n = pose.normal();
		boolean trusted = ((PoseAccessor) (Object) pose).klin$trusted();
		for (int start = 0; start < mesh.quads; start += BATCH) {
			int end = Math.min(mesh.quads, start + BATCH);
			try (MemoryStack stack = Stacks.push()) {
				long base = stack.nmalloc((end - start) * 4 * EntityVertex.STRIDE);
				long ptr = base;
				for (int q = start; q < end; q++) {
					int t = mesh.tint[q];
					int color = t < 0 ? -1 : ColorARGB.toABGR(t < tints.length ? tints[t] : -1);
					int lit = merge(mesh.light[q], light);
					int nrm = MatrixHelper.transformNormal(n, trusted, mesh.normal[q]);
					for (int i = 0; i < 4; i++) {
						int p = q * 12 + i * 3;
						float x = mesh.pos[p], y = mesh.pos[p + 1], z = mesh.pos[p + 2];
						EntityVertex.write(ptr, MatrixHelper.transformPositionX(m, x, y, z), MatrixHelper.transformPositionY(m, x, y, z),
							MatrixHelper.transformPositionZ(m, x, y, z), color, mesh.uv[q * 8 + i * 2], mesh.uv[q * 8 + i * 2 + 1], overlay, lit, nrm);
						ptr += EntityVertex.STRIDE;
					}
				}
				writer.push(stack, base, (end - start) * 4, EntityVertex.FORMAT);
			}
		}
		for (TextureAtlasSprite s : mesh.sprites) {
			SpriteUtil.INSTANCE.markSpriteActive(s);
		}
	}

	/** Sodium's BakedModelEncoder.mergeLighting: the brighter of each light channel, a quad's own 0 means "none". */
	private static int merge(int own, int light) {
		if (own == 0) {
			return light;
		}
		return Math.max(own & 0xFFFF, light & 0xFFFF) | Math.max(own >> 16 & 0xFFFF, light >> 16 & 0xFFFF) << 16;
	}
}
