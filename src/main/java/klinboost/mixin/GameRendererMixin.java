package klinboost.mixin;

import klinboost.Poses;
import klinboost.Prof;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Inject(method = "render", at = @At("HEAD"))
	//? if <26.3 {
	private void klin$newFrame(DeltaTracker tracker, boolean tick, CallbackInfo ci) {
	//?} else {
	/*private void klin$newFrame(CallbackInfo ci) {
	*///?}
		Poses.nextFrame();
		Prof.frame();
	}
}
