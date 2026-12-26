package klinboost.mixin;

import com.mojang.blaze3d.platform.Window;
//? if <26.3 {
import klinboost.Config;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
//?}
import org.spongepowered.asm.mixin.Mixin;

/**
 * Fullscreen that desktop capture (Discord, OBS) can see on Vulkan. Vanilla before 26.3 asks GLFW for real
 * fullscreen on the monitor; Windows then presents the game past the compositor and capture can freeze on the last
 * frame. With Config.borderlessFullscreen the game gets a borderless window one pixel wider than the monitor
 * instead, which stays composited. 26.3 and 26.4 already do this themselves, so there this class does nothing.
 */
@Mixin(Window.class)
public abstract class BorderlessFullscreenMixin {
	//? if <26.3 {
	/** True while our borderless window is up, so leaving fullscreen can give the window its frame back. */
	private static boolean klin$borderless;

	@Redirect(method = "setMode", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwSetWindowMonitor(JJIIIII)V", remap = false), require = 0)
	private void klin$setMonitor(long window, long monitor, int x, int y, int width, int height, int refreshRate) {
		if (monitor != 0L && Config.borderlessFullscreen) {
			int[] left = new int[1], top = new int[1];
			GLFW.glfwGetMonitorPos(monitor, left, top);
			GLFW.glfwSetWindowAttrib(window, GLFW.GLFW_DECORATED, GLFW.GLFW_FALSE);
			GLFW.glfwSetWindowMonitor(window, 0L, left[0], top[0], width + 1, height, GLFW.GLFW_DONT_CARE);
			klin$borderless = true;
			return;
		}
		if (monitor == 0L && klin$borderless) {
			GLFW.glfwSetWindowAttrib(window, GLFW.GLFW_DECORATED, GLFW.GLFW_TRUE);
			klin$borderless = false;
		}
		GLFW.glfwSetWindowMonitor(window, monitor, x, y, width, height, refreshRate);
	}
	//?}
}
