package klinboost.mixin.polydium;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Polydium keeps compiled SPIR-V on disk, keyed by shader name, source and type. {@code VulkanShaderOptMixin} changes
 * the source after the key is made, so without a new key the old compiled shaders would be loaded forever.
 */
@Pseudo
@Mixin(targets = "org.polyfrost.polydium.client.perf.SpirvCache", remap = false)
public abstract class SpirvCacheSaltMixin {
	@ModifyVariable(method = "file", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
	private static String klin$salt(String name) {
		return name + "#klinboost-src1";
	}
}
