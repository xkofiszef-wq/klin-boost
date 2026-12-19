package klinboost.mixin;

import klinboost.Config;
import klinboost.Prof;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Chests, signs, banners and heads past Config.farBlockEntities blocks are skipped (no render state, nothing drawn); beacon beams too with hide_small. */
@Mixin(BlockEntityRenderDispatcher.class)
public abstract class FarBlockEntitiesMixin {
	@Shadow
	private Vec3 cameraPos;

	@Inject(method = "tryExtractRenderState", at = @At("RETURN"))
	//? if <26.2 {
	private <E extends BlockEntity, S extends BlockEntityRenderState> void klin$count(E be, float partial, ModelFeatureRenderer.CrumblingOverlay crumbling, CallbackInfoReturnable<S> cir) {
	//?} else {
	/*private <E extends BlockEntity, S extends BlockEntityRenderState> void klin$count(E be, float partial, ModelFeatureRenderer.CrumblingOverlay crumbling, boolean extra, CallbackInfoReturnable<S> cir) {
	*///?}
		if (cir.getReturnValue() != null) {
			Prof.blockEntity();
		}
	}

	@Inject(method = "tryExtractRenderState", at = @At("HEAD"), cancellable = true)
	//? if <26.2 {
	private <E extends BlockEntity, S extends BlockEntityRenderState> void klin$far(E be, float partial, ModelFeatureRenderer.CrumblingOverlay crumbling, CallbackInfoReturnable<S> cir) {
	//?} else {
	/*private <E extends BlockEntity, S extends BlockEntityRenderState> void klin$far(E be, float partial, ModelFeatureRenderer.CrumblingOverlay crumbling, boolean extra, CallbackInfoReturnable<S> cir) {
	*///?}
		if (this.cameraPos == null) {
			return;
		}
		int far = Prof.farBlockEntities();
		if (far <= 0 && !Config.hideSmall) {
			return;
		}
		double d2 = be.getBlockPos().distToCenterSqr(this.cameraPos.x, this.cameraPos.y, this.cameraPos.z);
		boolean hide = far > 0 && d2 > (double) far * far
			&& (be instanceof ChestBlockEntity || be instanceof SignBlockEntity || be instanceof BannerBlockEntity || be instanceof SkullBlockEntity);
		if (hide || Config.hideSmall && be instanceof BeaconBlockEntity && d2 > (double) Config.SMALL_HIDE_DISTANCE * Config.SMALL_HIDE_DISTANCE) {
			cir.setReturnValue(null);
		}
	}
}
