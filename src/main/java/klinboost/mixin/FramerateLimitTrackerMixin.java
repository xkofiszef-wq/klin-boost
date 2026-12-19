package klinboost.mixin;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import klinboost.Smooth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Unlimited frame rate with VSync off becomes the monitor cap (Config.smoothFrames). */
@Mixin(FramerateLimitTracker.class)
public abstract class FramerateLimitTrackerMixin {
	@Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true, remap = false)
	private void klin$monitorCap(CallbackInfoReturnable<Integer> cir) {
		int limit = Smooth.limit(cir.getReturnValueI());
		if (limit != cir.getReturnValueI()) {
			cir.setReturnValue(limit);
		}
	}
}
