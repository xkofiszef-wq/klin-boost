package klinboost.mixin;

//? if <26 {
import com.mojang.blaze3d.systems.RenderSystem;
//?} else {
/*import net.minecraft.client.FramerateLimiter;
*///?}
import klinboost.Config;
import klinboost.Smooth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Even frame pacing in place of vanilla's limiter (Config.smoothFrames). */
//? if <26 {
@Mixin(RenderSystem.class)
//?} else {
/*@Mixin(FramerateLimiter.class)
*///?}
public abstract class RenderSystemMixin {
	@Inject(method = "limitDisplayFPS", at = @At("HEAD"), cancellable = true, remap = false)
	private static void klin$pace(int fps, CallbackInfo ci) {
		if (Config.smoothFrames) {
			Smooth.waitFrame(fps);
			ci.cancel();
		}
	}
}
