package klinboost;

import java.lang.reflect.Field;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/**
 * Klin installs Nvidium (terrain drawn with NVIDIA mesh shaders) only on cards that support it. It stays off unless
 * the player turns on "NVIDIA GPU terrain": on some computers it is slower than Sodium. Nvidium has its own runtime
 * switch, Nvidium.FORCE_DISABLE, read when the world renderer is built; it is set here at start and when toggled.
 */
public final class NvidiaTerrain implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		apply();
	}

	public static boolean installed() {
		return FabricLoader.getInstance().isModLoaded("nvidium");
	}

	/** Pushes Config.nvidiaTerrain to Nvidium; false when Nvidium is not there or its switch moved. */
	public static boolean apply() {
		if (!installed()) {
			return false;
		}
		try {
			Field f = Class.forName("me.cortex.nvidium.Nvidium").getField("FORCE_DISABLE");
			f.setBoolean(null, !Config.nvidiaTerrain);
			return true;
		} catch (ReflectiveOperationException | RuntimeException e) {
			System.err.println("[Klin Boost] Nvidium switch not found: " + e);
			return false;
		}
	}

	/** Called by the settings screen: switch and rebuild the terrain, so the change shows at once. */
	public static void toggle(boolean on) {
		Config.nvidiaTerrain = on;
		//? if <26.2 {
		if (apply() && Minecraft.getInstance().levelRenderer != null) {
			Minecraft.getInstance().levelRenderer.allChanged();
		}
		//?} else {
		/*if (apply() && Minecraft.getInstance().levelExtractor != null) {
			Minecraft.getInstance().levelExtractor.allChanged();
		}
		*///?}
	}
}
