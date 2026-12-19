package klinboost.mixin;

import klinboost.Prof;
//? if >=26.2 {
/*import net.minecraft.client.renderer.extract.LevelExtractor;
*///?} else {
import net.minecraft.client.renderer.LevelRenderer;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Times entity and block entity extraction. From 26.2 it lives in LevelExtractor, before that in LevelRenderer. */
//? if >=26.2 {
/*@Mixin(LevelExtractor.class)
*///?} else {
@Mixin(LevelRenderer.class)
//?}
public abstract class LevelExtractorMixin {
	@Inject(method = "extractVisibleEntities", at = @At("HEAD"))
	private void klin$entStart(CallbackInfo ci) {
		Prof.begin(Prof.ENT);
	}

	@Inject(method = "extractVisibleEntities", at = @At("RETURN"))
	private void klin$entEnd(CallbackInfo ci) {
		Prof.end(Prof.ENT);
	}

	@Inject(method = "extractVisibleBlockEntities", at = @At("HEAD"))
	private void klin$beStart(CallbackInfo ci) {
		Prof.begin(Prof.BE);
	}

	@Inject(method = "extractVisibleBlockEntities", at = @At("RETURN"))
	private void klin$beEnd(CallbackInfo ci) {
		Prof.end(Prof.BE);
	}
}
