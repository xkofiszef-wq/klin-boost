package klinboost.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import klinboost.Poses;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** In 26.2 vanilla's renderModel became prepareModel; the two calls we redirect are the same. */
@Mixin(ModelFeatureRenderer.class)
public abstract class ModelFeatureRendererMixin {
	@Shadow
	@Final
	private PoseStack poseStack;

	@SuppressWarnings("rawtypes")
	//? if <26.2 {
	@Redirect(method = "renderModel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/Model;setupAnim(Ljava/lang/Object;)V"))
	//?} else {
	/*@Redirect(method = "prepareModel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/Model;setupAnim(Ljava/lang/Object;)V"))
	*///?}
	private void klin$setup(Model model, Object state) {
		Poses.setup(model, state, this.poseStack);
	}

	//? if <26.2 {
	@Redirect(
		method = "renderModel",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/Model;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V")
	)
	//?} else {
	/*@Redirect(
		method = "prepareModel",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/Model;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V")
	)
	*///?}
	private void klin$render(Model<?> model, PoseStack stack, VertexConsumer out, int light, int overlay, int color) {
		Poses.render(model, stack, out, light, overlay, color);
	}
}
