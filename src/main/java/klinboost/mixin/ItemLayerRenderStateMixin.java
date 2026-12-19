package klinboost.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import klinboost.World;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Glint of held, dropped and framed items only near the camera (Config.glintDistance). The foil is switched off just
 * for this submit and put back after it; Sodium redirects the submit call itself, so that call is left alone.
 */
@Mixin(ItemStackRenderState.LayerRenderState.class)
public abstract class ItemLayerRenderStateMixin {
	@Shadow
	private ItemStackRenderState.FoilType foilType;
	@Unique
	private ItemStackRenderState.FoilType klin$saved;

	@Inject(method = "submit", at = @At("HEAD"))
	private void klin$dropGlint(PoseStack stack, SubmitNodeCollector out, int light, int overlay, int outline, CallbackInfo ci) {
		if (this.foilType != ItemStackRenderState.FoilType.NONE && World.glintTooFar(stack)) {
			this.klin$saved = this.foilType;
			this.foilType = ItemStackRenderState.FoilType.NONE;
		}
	}

	@Inject(method = "submit", at = @At("RETURN"))
	private void klin$restoreGlint(PoseStack stack, SubmitNodeCollector out, int light, int overlay, int outline, CallbackInfo ci) {
		if (this.klin$saved != null) {
			this.foilType = this.klin$saved;
			this.klin$saved = null;
		}
	}
}
