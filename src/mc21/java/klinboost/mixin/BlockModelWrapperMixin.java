package klinboost.mixin;

import java.util.List;
import java.util.function.Function;
import klinboost.OpaqueItems;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.item.BlockModelWrapper;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockModelWrapper.class)
public abstract class BlockModelWrapperMixin {
	@Inject(method = "detectRenderType", at = @At("RETURN"), cancellable = true)
	private static void klin$opaqueItems(List<BakedQuad> quads, CallbackInfoReturnable<Function<ItemStack, RenderType>> cir) {
		if (OpaqueItems.allOpaque(quads)) {
			cir.setReturnValue(OpaqueItems.CUTOUT_GETTER);
		}
	}
}
