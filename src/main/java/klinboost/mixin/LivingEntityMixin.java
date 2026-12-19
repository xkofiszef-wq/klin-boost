package klinboost.mixin;

import klinboost.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Potion effect particles of entities far from the camera spawn four times less often (Config.farEffectParticles). */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@ModifyArg(method = "tickEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
	private int klin$rarer(int bound) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!Config.farEffectParticles || !self.level().isClientSide()) {
			return bound;
		}
		Entity camera = Minecraft.getInstance().getCameraEntity();
		return camera != null && camera.distanceToSqr(self) > 24 * 24 ? bound * 4 : bound;
	}
}
