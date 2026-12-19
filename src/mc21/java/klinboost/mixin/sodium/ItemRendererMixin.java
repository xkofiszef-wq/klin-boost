package klinboost.mixin.sodium;

import java.util.List;
import com.mojang.blaze3d.vertex.PoseStack;
import klinboost.ItemMeshes;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** renderBakedItemQuads is Sodium's own method merged into ItemRenderer; a higher priority applies after it. */
@Mixin(value = ItemRenderer.class, priority = 1100)
public abstract class ItemRendererMixin {
	@Inject(method = "renderBakedItemQuads", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private static void klin$mesh(PoseStack.Pose pose, VertexBufferWriter writer, List<BakedQuad> quads, int[] tints, int light, int overlay, CallbackInfo ci) {
		if (ItemMeshes.render(pose, writer, quads, tints, light, overlay)) {
			ci.cancel();
		}
	}
}
