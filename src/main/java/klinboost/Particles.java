package klinboost;

import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;

/**
 * The game skips particles outside the screen but still draws those behind walls: smoke from a chimney behind a house,
 * lava drips in a cave below. Sodium already knows which 16x16x16 sections it could see this frame, so a particle in
 * a section it could not see is skipped. Asked once per section per frame. Render thread only.
 */
public final class Particles {
	private static final Long2ByteOpenHashMap SEEN = new Long2ByteOpenHashMap(); // 1 visible, 2 hidden

	private Particles() {
	}

	public static void nextFrame() {
		SEEN.clear();
	}

	public static boolean visible(double x, double y, double z) {
		SodiumWorldRenderer r = SodiumWorldRenderer.instanceNullable();
		if (r == null) {
			return true;
		}
		int sx = SectionPos.blockToSectionCoord(Mth.floor(x));
		int sy = SectionPos.blockToSectionCoord(Mth.floor(y));
		int sz = SectionPos.blockToSectionCoord(Mth.floor(z));
		long key = SectionPos.asLong(sx, sy, sz);
		byte b = SEEN.get(key);
		if (b == 0) {
			// Sodium widens the box by half a block, so a particle on a section border also counts its neighbour
			int bx = sx << 4, by = sy << 4, bz = sz << 4;
			b = r.isBoxVisible(bx, by, bz, bx + 16, by + 16, bz + 16) ? (byte) 1 : (byte) 2;
			SEEN.put(key, b);
		}
		return b == 1;
	}
}
