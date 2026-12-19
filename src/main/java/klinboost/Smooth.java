package klinboost;

import java.util.concurrent.locks.LockSupport;
import net.minecraft.client.Minecraft;

/**
 * Smooth frames (Config.smoothFrames):
 * - an unlimited frame rate with VSync off is capped a little under the monitor's refresh rate, so a G-Sync or
 *   FreeSync monitor shows every frame whole (no tearing) without VSync's delay, and the rate stays even;
 * - frames are paced on a fixed grid. Vanilla waits with glfwWaitEventsTimeout and starts the next interval from
 *   whenever it woke up, so frame times wobble by a millisecond or more; here the wait sleeps until just before the
 *   deadline and spins the rest, and the next deadline follows the previous one, not the wake up.
 */
public final class Smooth {
	private static final long SPIN_NANOS = 1_500_000L; // sleeping is only accurate to about a millisecond on Windows
	private static long next;

	private Smooth() {
	}

	/** The frame limit vanilla computed, or the monitor cap when it is unlimited (260) and VSync is off. */
	public static int limit(int vanilla) {
		Minecraft mc = Minecraft.getInstance();
		if (!Config.smoothFrames || vanilla < 260 || mc.options.enableVsync().get()) {
			return vanilla;
		}
		//? if <26.3 {
		int hz = mc.getWindow().getRefreshRate();
		//?} else {
		/*int hz = (int) mc.getWindow().findBestMonitor().currentMode().getRefreshRate();
		*///?}
		return hz >= 50 && hz < 260 ? hz - 3 : vanilla;
	}

	/** Waits until the next frame is due; replaces RenderSystem.limitDisplayFPS. */
	public static void waitFrame(int fps) {
		long period = 1_000_000_000L / Math.max(1, fps);
		long now = System.nanoTime();
		long target = next + period;
		if (target < now || target - now > 2 * period) {
			next = now; // behind (a slow frame) or the limit changed: start a new grid here instead of catching up
			return;
		}
		long sleep;
		while ((sleep = target - System.nanoTime() - SPIN_NANOS) > 0) {
			LockSupport.parkNanos(sleep);
		}
		while (System.nanoTime() < target) {
			Thread.onSpinWait();
		}
		next = target;
	}
}
