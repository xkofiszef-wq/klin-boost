package klinboost;

import java.util.Arrays;

/**
 * Dropped items: beyond Config.ITEM_LOD_DISTANCE a stack is drawn as one copy instead of a small pile, and with
 * Config.itemCap only the nearest items are drawn. The cap uses last frame's distances (a histogram by block), so
 * nothing gets sorted. Render thread only.
 */
public final class Items {
	private static final int[] COUNT = new int[129]; // items vanilla would draw, by distance in blocks (128 = farther)
	private static int cutoff = Integer.MAX_VALUE; // in blocks; items at or beyond it are skipped

	private Items() {
	}

	public static void nextFrame() {
		int cap = Prof.itemCap(), sum = 0, c = Integer.MAX_VALUE;
		if (cap > 0) {
			for (int i = 0; i < COUNT.length; i++) {
				sum += COUNT[i];
				if (sum > cap) {
					c = Math.max(1, i); // items within the first block always stay
					break;
				}
			}
		}
		cutoff = c;
		Arrays.fill(COUNT, 0);
	}

	/** Called for every dropped item vanilla would draw; false hides it. */
	public static boolean keep(double distanceSq) {
		int d = (int) Math.min(128, Math.sqrt(distanceSq));
		COUNT[d]++;
		return d < cutoff;
	}

	public static boolean farForLod(double distanceSq) {
		return Config.itemLod && distanceSq > Config.ITEM_LOD_DISTANCE * Config.ITEM_LOD_DISTANCE;
	}
}
