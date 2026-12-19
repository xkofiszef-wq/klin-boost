package klinboost.mixin;

import klinboost.Config;
import net.minecraft.client.renderer.entity.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Name tags up to Config.nameTagDistance blocks instead of vanilla's 64. */
@Mixin(EntityRenderer.class)
public abstract class NameTagDistanceMixin {
	//? if <26.2 {
	@ModifyConstant(method = "extractRenderState", constant = @Constant(doubleValue = 4096.0))
	private double klin$nameDistance(double vanilla) {
		double d = Config.nameTagDistance;
		return d * d;
	}
	//?} else {
	/*// from 26.2 the 64 blocks are passed as a plain distance to extractNameTags
	@ModifyConstant(method = "extractNameTags(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V", constant = @Constant(doubleValue = 64.0))
	private double klin$nameDistance(double vanilla) {
		return Config.nameTagDistance;
	}
	*///?}
}
