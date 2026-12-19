package klinboost.mixin;

import klinboost.Prof;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Counts the entities drawn each frame for the profiler. */
@Mixin(EntityRenderDispatcher.class)
public abstract class ProfEntityMixin {
	@Inject(method = "extractEntity", at = @At("HEAD"))
	private void klin$count(Entity entity, float partial, CallbackInfoReturnable<EntityRenderState> cir) {
		Prof.entity();
	}
}
