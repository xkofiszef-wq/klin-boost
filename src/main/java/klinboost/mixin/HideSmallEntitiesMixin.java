package klinboost.mixin;

import klinboost.Config;
import klinboost.Prof;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * With hide_small on, XP orbs, stopped arrows, armor stands and item frames past 16 blocks are not drawn.
 * When auto fix has tightened the entity level, unnamed passive animals past its distance and hostile mobs past 48 blocks go too (never players, pets, bosses or named NPCs).
 */
@Mixin(EntityRenderer.class)
public abstract class HideSmallEntitiesMixin {
	@Inject(method = "shouldRender", at = @At("RETURN"), cancellable = true)
	//? if <26.3 {
	private void klin$hide(Entity entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
	//?} else {
	/*private void klin$hide(Entity entity, Frustum frustum, double x, double y, double z, float partial, CallbackInfoReturnable<Boolean> cir) {
	*///?}
		if (!cir.getReturnValueZ()) {
			return;
		}
		double d2 = entity.distanceToSqr(x, y, z);
		if (Config.hideSmall) {
			boolean small = entity instanceof ExperienceOrb || entity instanceof ArmorStand || entity instanceof ItemFrame
				// a flying arrow stays visible: only one that has stopped moving is hidden
				|| entity instanceof AbstractArrow && entity.getDeltaMovement().lengthSqr() < 1.0E-4;
			if (small && d2 > (double) Config.SMALL_HIDE_DISTANCE * Config.SMALL_HIDE_DISTANCE) {
				cir.setReturnValue(false);
				return;
			}
		}
		int mob = Prof.mobDistance();
		if (mob > 0 && !entity.hasCustomName() && d2 > (double) cullDistance(entity, mob) * cullDistance(entity, mob)) {
			cir.setReturnValue(false);
		}
	}

	/** Passive animals go at the level distance; hostile mobs only past 48 blocks (they still shoot); pets, bosses, players and the rest never. */
	private static int cullDistance(Entity e, int level) {
		if (e instanceof TamableAnimal || e instanceof Player || e instanceof EnderDragon || e instanceof WitherBoss) {
			return Integer.MAX_VALUE;
		}
		return e instanceof Animal ? level : e instanceof Enemy ? Math.max(level, 48) : Integer.MAX_VALUE;
	}
}
