package klinboost.mixin.sodium;

import klinboost.Particles;
import net.minecraft.client.particle.QuadParticleGroup;
import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Particles in sections Sodium could not see this frame are skipped, like those outside the screen. */
@Mixin(QuadParticleGroup.class)
public abstract class QuadParticleGroupMixin {
	@Redirect(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/culling/Frustum;pointInFrustum(DDD)Z"))
	private boolean klin$visible(Frustum frustum, double x, double y, double z) {
		return frustum.pointInFrustum(x, y, z) && Particles.visible(x, y, z);
	}
}
