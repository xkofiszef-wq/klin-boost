package klinboost.mixin;

import klinboost.Prof;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** With particle_cap set, a new particle is dropped while the engine already holds that many (vanilla caps each layer at 16384). */
@Mixin(ParticleEngine.class)
public abstract class ParticleCapMixin {
	@Shadow
	private Map<?, ParticleGroup<?>> particles;

	@Inject(method = "extract", at = @At("HEAD"))
	private void klin$extractStart(CallbackInfo ci) {
		Prof.begin(Prof.PART);
	}

	@Inject(method = "extract", at = @At("RETURN"))
	private void klin$extractEnd(CallbackInfo ci) {
		Prof.end(Prof.PART);
		int total = 0;
		for (ParticleGroup<?> g : this.particles.values()) {
			total += g.size();
		}
		Prof.particles(total);
	}

	@Inject(method = "add", at = @At("HEAD"), cancellable = true)
	private void klin$cap(Particle particle, CallbackInfo ci) {
		int cap = Prof.particleCap();
		if (cap <= 0) {
			return;
		}
		// the count is refreshed once per frame in extract; adds since then are counted on top
		if (Prof.particleCount() >= cap) {
			ci.cancel();
		} else {
			Prof.particleAdded();
		}
	}
}
