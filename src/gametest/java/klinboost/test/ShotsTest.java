package klinboost.test;

import klinboost.Config;
import klinboost.gui.SettingsScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
//? if <26.3 {
import org.lwjgl.glfw.GLFW;
//?}

// Test only. Run with -Dklinshots=1. Shoots the settings screen in a small, a normal and a large window at
// several GUI scales, then (before 26.3) enters fullscreen with and without Config.borderlessFullscreen and logs
// "KLINFS ..." with what GLFW reports for the window.
public class ShotsTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (System.getProperty("klinshots") == null) {
			return;
		}
		context.runOnClient(client -> client.options.getSoundSourceOptionInstance(net.minecraft.sounds.SoundSource.MASTER).set(0.0));
		int[][] cases = {{640, 360, 3}, {854, 480, 4}, {854, 480, 0}, {1600, 900, 2}, {1600, 900, 1}};
		for (int[] c : cases) {
			context.runOnClient(client -> {
				if (System.getProperty("klinshots.noresize") == null) {
					client.getWindow().setWindowed(c[0], c[1]);
				}
				client.options.guiScale().set(c[2]);
			});
			context.waitTicks(10);
			context.setScreen(() -> new SettingsScreen(null));
			context.waitTicks(10);
			context.takeScreenshot("settings_" + c[0] + "x" + c[1] + "_gui" + c[2]);
			context.setScreen(() -> null);
		}
		//? if <26.3 {
		for (boolean borderless : new boolean[] {true, false}) {
			Config.borderlessFullscreen = borderless;
			context.runOnClient(client -> client.getWindow().toggleFullScreen());
			context.waitTicks(40);
			context.runOnClient(client -> report("enter borderless=" + borderless, client.getWindow().handle()));
			context.takeScreenshot("fullscreen_" + borderless);
			context.runOnClient(client -> client.getWindow().toggleFullScreen());
			context.waitTicks(40);
			context.runOnClient(client -> report("leave borderless=" + borderless, client.getWindow().handle()));
		}
		//?}
	}

	//? if <26.3 {
	private static void report(String label, long window) {
		int[] w = new int[1], h = new int[1];
		GLFW.glfwGetWindowSize(window, w, h);
		var mode = GLFW.glfwGetVideoMode(GLFW.glfwGetPrimaryMonitor());
		System.out.println("KLINFS " + label + " window=" + w[0] + "x" + h[0] + " monitor=" + mode.width() + "x" + mode.height()
			+ " glfwMonitor=" + (GLFW.glfwGetWindowMonitor(window) != 0L) + " decorated=" + GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_DECORATED));
	}
	//?}
}
