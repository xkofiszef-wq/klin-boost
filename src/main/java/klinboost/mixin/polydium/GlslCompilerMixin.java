package klinboost.mixin.polydium;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Polydium compiles resource-pack shaders with shaderc at GLSL 150, which rejects a backslash at the end of a line
 * (OpenGL drivers accept it). A pack that uses it (e.g. in a #define) makes the shader fail, the game drops every
 * selected pack and a server with a required pack kicks you. Joining the lines gives the same code.
 * Done twice: on the raw source, and again after #moj_import is expanded (an included file can have them too).
 */
@Pseudo
@Mixin(targets = "org.polyfrost.polydium.vulkan.glsl.GlslCompiler", remap = false)
public abstract class GlslCompilerMixin {
	// index 2 = the source (0 this, 1 name, 2 source, 3 type)
	@ModifyVariable(method = "createIntermediary", at = @At("HEAD"), argsOnly = true, index = 2, require = 0)
	private String klin$joinRaw(String source) {
		return klin$join(source);
	}

	@ModifyVariable(method = "createIntermediary", at = @At(value = "STORE", ordinal = 0), index = 2, require = 0)
	private String klin$joinExpanded(String source) {
		return klin$join(source);
	}

	private static String klin$join(String source) {
		String joined = source.replaceAll("\\\\[ \\t]*\\r?\\n", "");
		if (joined.length() != source.length()) {
			System.out.println("[klinboost] joined backslash line continuations in a shader for Polydium");
		}
		return joined;
	}
}
