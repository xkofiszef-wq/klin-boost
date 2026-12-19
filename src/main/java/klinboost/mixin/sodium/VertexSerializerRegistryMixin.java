package klinboost.mixin.sodium;

//? if =26.3 {
/*import com.mojang.renderpearl.api.vertex.VertexFormat;
*///?} else {
import com.mojang.blaze3d.vertex.VertexFormat;
//?}
import klinboost.Serializers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.vertex.serializers.VertexSerializerRegistryImpl", remap = false)
public abstract class VertexSerializerRegistryMixin {
	@Inject(method = "get", at = @At("HEAD"), cancellable = true, require = 0)
	private void klin$recent(VertexFormat from, VertexFormat to, CallbackInfoReturnable<Object> cir) {
		Object hit = Serializers.find(from, to);
		if (hit != null) {
			cir.setReturnValue(hit);
		}
	}

	@Inject(method = "get", at = @At("RETURN"), require = 0)
	private void klin$remember(VertexFormat from, VertexFormat to, CallbackInfoReturnable<Object> cir) {
		Serializers.remember(from, to, cir.getReturnValue());
	}
}
