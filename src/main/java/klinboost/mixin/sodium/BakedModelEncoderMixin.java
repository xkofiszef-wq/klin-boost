package klinboost.mixin.sodium;

import klinboost.Stacks;
import org.lwjgl.system.MemoryStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.immediate.model.BakedModelEncoder", remap = false)
public abstract class BakedModelEncoderMixin {
	@Redirect(
		//? if <26 {
		method = {
			"writeQuadVertices(Lnet/caffeinemc/mods/sodium/api/vertex/buffer/VertexBufferWriter;Lnet/minecraft/class_4587$class_4665;Lnet/caffeinemc/mods/sodium/client/model/quad/ModelQuadView;IIIZ)V",
			"writeQuadVertices(Lnet/caffeinemc/mods/sodium/api/vertex/buffer/VertexBufferWriter;Lnet/minecraft/class_4587$class_4665;Lnet/caffeinemc/mods/sodium/client/model/quad/ModelQuadView;FFFF[F[II)V"
		},
		//?} else {
		/*method = "writeQuadVertices",
		*///?}
		at = @At(value = "INVOKE", target = "Lorg/lwjgl/system/MemoryStack;stackPush()Lorg/lwjgl/system/MemoryStack;"),
		require = 0
	)
	private static MemoryStack klin$stack() {
		return Stacks.push();
	}
}
