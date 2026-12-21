package klinboost.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Mojang's Vulkan backend compiles shaders with shaderc optimisation level 0. There, indexing a big global
 * {@code const} array with a variable index makes glslang copy the whole array into a local variable at every access.
 * A pack shader with lookup tables (hundreds of accesses after inlining) then spends its time copying them, far slower
 * than on OpenGL. Dropping {@code const} on such arrays keeps one shared variable. Off with -Dklinboost.off=shaderopt.
 */
@Pseudo
@Mixin(targets = "com.mojang.blaze3d.vulkan.glsl.GlslCompiler", remap = false)
public abstract class VulkanShaderOptMixin {
	// index 2 = the source (0 this, 1 name, 2 source, 3 type)
	@ModifyVariable(method = "createIntermediary", at = @At("HEAD"), argsOnly = true, index = 2, require = 0)
	private String klin$source(String source) {
		return klinboost.Shaders.fix(source);
	}
}
