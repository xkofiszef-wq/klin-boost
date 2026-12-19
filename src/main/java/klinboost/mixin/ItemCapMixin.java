package klinboost.mixin;

import klinboost.Config;
import klinboost.Items;
import klinboost.Prof;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Only the nearest Config.itemCap dropped items are drawn. */
@Mixin(EntityRenderer.class)
public abstract class ItemCapMixin {
	@Inject(method = "shouldRender", at = @At("RETURN"), cancellable = true)
	//? if <26.3 {
	private void klin$cap(Entity entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
	//?} else {
	/*private void klin$cap(Entity entity, Frustum frustum, double x, double y, double z, float partial, CallbackInfoReturnable<Boolean> cir) {
	*///?}
		if (Prof.itemCap() > 0 && cir.getReturnValueZ() && (Object) this instanceof ItemEntityRenderer && !Items.keep(entity.distanceToSqr(x, y, z))) {
			cir.setReturnValue(false);
		}
	}
}
