package klinboost.mixin;

import klinboost.Config;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sign text only within Config.signTextDistance blocks: farther it cannot be read anyway, the board still shows. */
@Mixin(AbstractSignRenderer.class)
public abstract class SignTextDistanceMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/level/block/entity/SignBlockEntity;Lnet/minecraft/client/renderer/blockentity/state/SignRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V", at = @At("RETURN"))
	private void klin$farText(SignBlockEntity sign, SignRenderState state, float partial, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay crumbling, CallbackInfo ci) {
		int d = Config.signTextDistance;
		if (d > 0 && camera.distanceToSqr(Vec3.atCenterOf(sign.getBlockPos())) > (double) d * d) {
			state.frontText = null;
			state.backText = null;
		}
	}
}
