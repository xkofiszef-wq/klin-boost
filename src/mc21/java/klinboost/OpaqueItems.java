package klinboost;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;
import com.mojang.blaze3d.platform.NativeImage;
import klinboost.mixin.SpriteContentsAccessor;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.item.ItemStack;

/**
 * Flat items (swords, tools, most items) are drawn as translucent, so every frame the game sorts all their quads by
 * distance. An item whose texture has only fully clear and fully solid pixels looks the same drawn as cutout, which
 * needs no sorting. Vanilla already does exactly this for non-translucent block items.
 */
public final class OpaqueItems {
	private static final RenderType CUTOUT = RenderTypes.entityCutout(TextureAtlas.LOCATION_ITEMS);
	public static final Function<ItemStack, RenderType> CUTOUT_GETTER = stack -> CUTOUT;
	// models bake on several threads; sprites are replaced on every resource reload
	private static final Map<SpriteContents, Boolean> SEEN = Collections.synchronizedMap(new WeakHashMap<>());

	private OpaqueItems() {
	}

	public static boolean allOpaque(List<BakedQuad> quads) {
		if (quads.isEmpty() || !quads.get(0).sprite().atlasLocation().equals(TextureAtlas.LOCATION_ITEMS)) {
			return false;
		}
		for (BakedQuad quad : quads) {
			if (!SEEN.computeIfAbsent(quad.sprite().contents(), OpaqueItems::opaque)) {
				return false;
			}
		}
		return true;
	}

	/** No pixel between fully clear and fully solid, in any animation frame. */
	static boolean opaque(SpriteContents contents) {
		NativeImage image = ((SpriteContentsAccessor) contents).klin$image();
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int alpha = image.getPixel(x, y) >>> 24;
				if (alpha != 0 && alpha != 255) {
					return false;
				}
			}
		}
		return true;
	}
}
