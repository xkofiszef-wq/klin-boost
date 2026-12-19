package klinboost.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ModelPart.class)
public interface ModelPartInvoker {
	@Invoker("compile")
	void klin$compile(PoseStack.Pose pose, VertexConsumer out, int light, int overlay, int color);
}
