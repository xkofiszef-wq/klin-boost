package klinboost.mixin;

import klinboost.Prof;
import klinboost.World;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
	//? if <26.2 {
	@Inject(method = "renderLevel", at = @At("HEAD"))
	//?} else {
	/*@Inject(method = "render", at = @At("HEAD"))
	*///?}
	private void klin$start(CallbackInfo ci) {
		World.start();
		Prof.worldBegin();
	}

	//? if <26.2 {
	@Inject(method = "renderLevel", at = @At("RETURN"))
	//?} else {
	/*@Inject(method = "render", at = @At("RETURN"))
	*///?}
	private void klin$end(CallbackInfo ci) {
		World.end();
		Prof.worldEnd();
	}
}
