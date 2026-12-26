package klinboost;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Turns patches on and off. Sodium patches load only with Sodium. -Dklinboost.off=items,poses,stack,serializer,mesh,particles,glint,itemlod,effects,distances,smooth,shaderopt,fullscreen
 * switches single patches off (for measuring each one, or as a way out if one clashes with another mod).
 */
public final class Plugin implements IMixinConfigPlugin {
	private static final Set<String> OFF = Arrays.stream(System.getProperty("klinboost.off", "").split(","))
		.map(String::trim)
		.filter(s -> !s.isEmpty()) // "" would match the always-on mixins
		.collect(Collectors.toSet());

	@Override
	public boolean shouldApplyMixin(String target, String mixin) {
		String name = mixin.substring(mixin.lastIndexOf('.') + 1);
		String patch = switch (name) {
			case "BlockModelWrapperMixin", "SpriteContentsAccessor" -> "items";
			case "ModelFeatureRendererMixin", "ModelPartInvoker", "ModelPartMixin" -> "poses";
			case "EntityRendererMixin", "BakedModelEncoderMixin" -> "stack";
			case "VertexSerializerRegistryMixin" -> "serializer";
			case "ItemRendererMixin", "PoseAccessor" -> "mesh";
			case "QuadParticleGroupMixin" -> "particles";
			case "EquipmentLayerRendererMixin", "ItemLayerRenderStateMixin" -> "glint";
			case "ItemEntityRendererMixin", "ItemCapMixin" -> "itemlod";
			case "LivingEntityMixin" -> "effects";
			case "FramerateLimitTrackerMixin", "RenderSystemMixin" -> "smooth";
			case "NameTagDistanceMixin", "SignTextDistanceMixin" -> "distances";
			case "VulkanShaderOptMixin", "SpirvCacheSaltMixin" -> "shaderopt";
			case "BorderlessFullscreenMixin" -> "fullscreen";
			default -> "";
		};
		if (OFF.contains(patch) || OFF.contains("all")) {
			return false;
		}
		return (!mixin.contains(".sodium.") || FabricLoader.getInstance().isModLoaded("sodium"))
			&& (!mixin.contains(".polydium.") || FabricLoader.getInstance().isModLoaded("polydium"));
	}

	@Override
	public void onLoad(String mixinPackage) {
	}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public void acceptTargets(Set<String> mine, Set<String> others) {
	}

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {
	}

	@Override
	public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {
	}
}
