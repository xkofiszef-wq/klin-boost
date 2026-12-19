package klinboost;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * Measures where a frame's time goes (entities, block entities, particles, the rest of the world, the HUD) and, with
 * Config.autoFix, steps the limits of the costliest of the first three up while FPS is under the target and back down
 * when it is comfortably over. Render thread only. Entity and block-entity timings cover extraction (the part that grows
 * with their number); drawing is in "world", so the pick adds a small per-object estimate, see score().
 */
public final class Prof {
	public static final int ENT = 0, BE = 1, PART = 2, WORLD = 3, GUI = 4, N = 5;
	private static final String[] NAME = {"Entities", "Block entities", "Particles", "World", "HUD"};
	/** Limits per level 0..3; 0 = no limit. */
	private static final int[] MOB_DIST = {0, 48, 32, 20}, ITEM_CAP = {0, 400, 200, 100}, FAR_BE = {0, 64, 40, 24}, PARTICLES = {0, 3000, 1500, 600};

	private static final long[] START = new long[N], FRAME_SUM = new long[N], WIN_SUM = new long[N];
	private static final double[] MS = new double[N];
	private static final int[] LEVEL = new int[3];
	private static long worldTotal, lastFrame, winTime;
	private static boolean on;
	private static int partAdded;
	private static List<String> cached = new ArrayList<>();
	private static int frames, ents, bes, parts, entsShown, besShown, partsShown, low, high;
	private static double fps;

	private Prof() {
	}

	public static void begin(int c) {
		if (!on) {
			return;
		}
		START[c] = System.nanoTime();
	}

	public static void end(int c) {
		if (!on) {
			return;
		}
		FRAME_SUM[c] += System.nanoTime() - START[c];
	}

	public static void worldBegin() {
		if (!on) {
			return;
		}
		worldTotal = System.nanoTime();
	}

	public static void worldEnd() {
		if (!on) {
			return;
		}
		long t = System.nanoTime() - worldTotal - FRAME_SUM[ENT] - FRAME_SUM[BE] - FRAME_SUM[PART];
		FRAME_SUM[WORLD] += Math.max(0, t);
	}

	public static void entity() {
		if (on) {
			ents++;
		}
	}

	public static void blockEntity() {
		if (on) {
			bes++;
		}
	}

	public static void particles(int n) {
		parts = n;
		partAdded = 0;
	}

	/** Particles counted at the last frame plus those accepted since. */
	public static int particleCount() {
		return parts + partAdded;
	}

	public static void particleAdded() {
		partAdded++;
	}

	/** Only a loaded level with no screen open, a focused window and no pause says anything about the scene. */
	private static boolean playing() {
		Minecraft mc = Minecraft.getInstance();
		//? if <26.2 {
		return mc.level != null && mc.screen == null && mc.isWindowActive() && !mc.isPaused();
		//?} else {
		/*return mc.level != null && mc.gui.screen() == null && mc.isWindowActive() && !mc.isPaused();
		*///?}
	}

	/** Once per frame, at the start of GameRenderer.render. */
	public static void frame() {
		long now = System.nanoTime();
		on = Config.autoFix || Config.profHud;
		if (!on) {
			lastFrame = 0;
			return;
		}
		boolean hitch = lastFrame != 0 && now - lastFrame > 500_000_000L; // a reload or a load screen, not the scene
		if (hitch || !playing()) {
			discardWindow();
			if (Minecraft.getInstance().level == null) {
				LEVEL[0] = LEVEL[1] = LEVEL[2] = 0;
			}
			lastFrame = now;
			return;
		}
		if (lastFrame != 0) {
			winTime += now - lastFrame;
			frames++;
			for (int i = 0; i < N; i++) {
				WIN_SUM[i] += FRAME_SUM[i];
			}
			entsShown += ents;
			besShown += bes;
			partsShown += parts;
		}
		lastFrame = now;
		for (int i = 0; i < N; i++) {
			FRAME_SUM[i] = 0;
		}
		ents = bes = 0;
		if (winTime >= 1_000_000_000L && frames > 0) {
			window();
		}
	}

	private static void discardWindow() {
		for (int i = 0; i < N; i++) {
			FRAME_SUM[i] = 0;
			WIN_SUM[i] = 0;
		}
		winTime = 0;
		frames = 0;
		ents = bes = 0;
		entsShown = besShown = partsShown = 0;
		low = high = 0;
	}

	private static void window() {
		fps = frames * 1.0E9 / winTime;
		for (int i = 0; i < N; i++) {
			MS[i] = WIN_SUM[i] / 1.0E6 / frames;
			WIN_SUM[i] = 0;
		}
		entsShown /= frames;
		besShown /= frames;
		partsShown /= frames;
		winTime = 0;
		frames = 0;
		if (Config.autoFix) {
			regulate();
		} else {
			LEVEL[0] = LEVEL[1] = LEVEL[2] = 0;
		}
		if (Config.profHud) {
			cached = buildLines();
		}
		entsShown = besShown = partsShown = 0;
	}

	private static double score(int c) {
		// drawing is not timed here, so each object gets a rough cost on top of its extraction time
		return c == ENT ? MS[ENT] + 0.02 * entsShown : c == BE ? MS[BE] + 0.01 * besShown : MS[PART] + 0.0005 * partsShown;
	}

	private static void regulate() {
		if (fps < Config.autoTarget) {
			high = 0;
			if (++low >= 2) { // two slow seconds in a row, so one hitch changes nothing
				low = 0;
				int worst = 0;
				for (int c = 1; c < 3; c++) {
					if (score(c) > score(worst) || LEVEL[worst] >= 3) {
						worst = c;
					}
				}
				for (int k = 0; k < 3; k++) { // the costliest that can still go up
					int c = (worst + k) % 3;
					if (LEVEL[c] < 3) {
						LEVEL[c]++;
						System.out.println("[klinboost] auto fix: " + NAME[c] + " level " + LEVEL[c] + String.format(" (%.0f FPS)", fps));
						break;
					}
				}
			}
		} else if (fps > Config.autoTarget * 1.25) {
			low = 0;
			if (++high >= 5) { // five good seconds before giving anything back
				high = 0;
				int top = 0;
				for (int c = 1; c < 3; c++) {
					if (LEVEL[c] > LEVEL[top]) {
						top = c;
					}
				}
				if (LEVEL[top] > 0) {
					LEVEL[top]--;
					System.out.println("[klinboost] auto fix: " + NAME[top] + " level " + LEVEL[top] + String.format(" (%.0f FPS)", fps));
				}
			}
		} else {
			low = high = 0;
		}
	}

	/** The smaller non-zero limit of the player's setting and the automatic one; 0 if neither limits. */
	private static int merge(int manual, int auto) {
		return manual <= 0 ? auto : auto <= 0 ? manual : Math.min(manual, auto);
	}

	public static int mobDistance() {
		return MOB_DIST[LEVEL[ENT]];
	}

	public static int itemCap() {
		return merge(Config.itemCap, ITEM_CAP[LEVEL[ENT]]);
	}

	public static int farBlockEntities() {
		return merge(Config.farBlockEntities, FAR_BE[LEVEL[BE]]);
	}

	public static int particleCap() {
		return merge(Config.particleCap, PARTICLES[LEVEL[PART]]);
	}

	/** HUD lines, costliest first; rebuilt once per measuring window. */
	public static List<String> lines() {
		return cached;
	}

	private static List<String> buildLines() {
		List<String> out = new ArrayList<>();
		out.add(String.format("FPS %.0f", fps));
		Integer[] order = {ENT, BE, PART, WORLD, GUI};
		java.util.Arrays.sort(order, (a, b) -> Double.compare(MS[b], MS[a]));
		for (int c : order) {
			String n = c == ENT ? " (" + entsShown + ")" : c == BE ? " (" + besShown + ")" : c == PART ? " (" + partsShown + ")" : "";
			String lv = c < 3 && LEVEL[c] > 0 ? "  auto " + LEVEL[c] : "";
			out.add(String.format("%s %.1f ms%s%s", NAME[c], MS[c], n, lv));
		}
		return out;
	}
}
