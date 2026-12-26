package klinboost;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/**
 * config/klinboost.properties: the patches that can change what you see a little, each with a switch. Written with
 * the defaults on first start; the in-game settings screen (or Klin, or a text editor) changes it. Render thread only.
 */
public final class Config {
	public static final int DEFAULT_GLINT = 32, DEFAULT_ITEM_CAP = 600, DEFAULT_NAMES = 64, DEFAULT_SIGNS = 24;
	/** Enchantment glint on armour and items only within this many blocks; 0 = at any distance. */
	public static int glintDistance = DEFAULT_GLINT;
	/** Dropped items farther than ITEM_LOD_DISTANCE blocks drawn as one copy instead of a pile. */
	public static boolean itemLod = true;
	public static final int ITEM_LOD_DISTANCE = 16;
	/** At most this many dropped items drawn, the nearest ones; 0 = all. */
	public static int itemCap = DEFAULT_ITEM_CAP;
	/** Potion effect particles of entities farther than 24 blocks spawned four times less often. */
	public static boolean farEffectParticles = true;
	/** Name tags up to this many blocks (vanilla: 64). */
	public static int nameTagDistance = DEFAULT_NAMES;
	/** Sign text up to this many blocks; 0 = at any distance (vanilla). */
	public static int signTextDistance = DEFAULT_SIGNS;
	/** Terrain through Nvidium (NVIDIA mesh shaders) when Klin installed it; off by default. */
	public static boolean nvidiaTerrain = false;
	/** Even frame pacing and, with an unlimited frame rate and VSync off, a cap just under the monitor's rate. */
	public static boolean smoothFrames = true;
	/** Watch the frame time and tighten the costliest of entities, block entities and particles while FPS is under autoTarget. */
	public static boolean autoFix = false;
	public static int autoTarget = 60;
	/** Small panel with where the frame time goes. */
	public static boolean profHud = false;
	/** XP orbs, stuck arrows, armor stands, item frames and beacon beams hidden past SMALL_HIDE_DISTANCE blocks. */
	public static boolean hideSmall = false;
	public static final int SMALL_HIDE_DISTANCE = 16;
	/** Chests, signs, banners and heads not drawn past this many blocks; 0 = vanilla. */
	public static int farBlockEntities = 0;
	/** New particles dropped while this many exist; 0 = vanilla. */
	public static int particleCap = 0;
	/** Fullscreen as a borderless window one pixel wider than the monitor, so desktop capture (Discord, OBS) keeps getting frames. Minecraft before 26.3 only. */
	public static boolean borderlessFullscreen = false;

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("klinboost.properties");

	static {
		if (Files.exists(FILE)) {
			Properties p = new Properties();
			try (Reader r = Files.newBufferedReader(FILE)) {
				p.load(r);
			} catch (IOException e) {
				System.err.println("[Klin Boost] config not read, defaults used: " + e);
			}
			glintDistance = number(p, "glint_distance", DEFAULT_GLINT);
			itemLod = Boolean.parseBoolean(p.getProperty("item_lod", "true"));
			itemCap = number(p, "item_cap", DEFAULT_ITEM_CAP);
			farEffectParticles = Boolean.parseBoolean(p.getProperty("far_effect_particles", "true"));
			nameTagDistance = Math.max(1, number(p, "name_tag_distance", DEFAULT_NAMES));
			signTextDistance = number(p, "sign_text_distance", DEFAULT_SIGNS);
			nvidiaTerrain = Boolean.parseBoolean(p.getProperty("nvidia_terrain", "false"));
			smoothFrames = Boolean.parseBoolean(p.getProperty("smooth_frames", "true"));
			autoFix = Boolean.parseBoolean(p.getProperty("auto_fix", "false"));
			autoTarget = Math.max(20, number(p, "auto_target_fps", 60));
			profHud = Boolean.parseBoolean(p.getProperty("prof_hud", "false"));
			hideSmall = Boolean.parseBoolean(p.getProperty("hide_small", "false"));
			farBlockEntities = number(p, "far_block_entities", 0);
			particleCap = number(p, "particle_cap", 0);
			borderlessFullscreen = Boolean.parseBoolean(p.getProperty("borderless_fullscreen", "false"));
		}
		save(); // writes the file with every key on first start and after an update adds keys
	}

	private Config() {
	}

	/** Defaults back, as on a fresh install. */
	public static void reset() {
		glintDistance = DEFAULT_GLINT;
		itemLod = true;
		itemCap = DEFAULT_ITEM_CAP;
		farEffectParticles = true;
		nameTagDistance = DEFAULT_NAMES;
		signTextDistance = DEFAULT_SIGNS;
		nvidiaTerrain = false;
		smoothFrames = true;
		autoFix = false;
		autoTarget = 60;
		profHud = false;
		hideSmall = false;
		farBlockEntities = 0;
		particleCap = 0;
		borderlessFullscreen = false;
	}

	public static void save() {
		Properties p = new Properties();
		p.setProperty("glint_distance", Integer.toString(glintDistance));
		p.setProperty("item_lod", Boolean.toString(itemLod));
		p.setProperty("item_cap", Integer.toString(itemCap));
		p.setProperty("far_effect_particles", Boolean.toString(farEffectParticles));
		p.setProperty("name_tag_distance", Integer.toString(nameTagDistance));
		p.setProperty("sign_text_distance", Integer.toString(signTextDistance));
		p.setProperty("nvidia_terrain", Boolean.toString(nvidiaTerrain));
		p.setProperty("smooth_frames", Boolean.toString(smoothFrames));
		p.setProperty("auto_fix", Boolean.toString(autoFix));
		p.setProperty("auto_target_fps", Integer.toString(autoTarget));
		p.setProperty("prof_hud", Boolean.toString(profHud));
		p.setProperty("hide_small", Boolean.toString(hideSmall));
		p.setProperty("far_block_entities", Integer.toString(farBlockEntities));
		p.setProperty("particle_cap", Integer.toString(particleCap));
		p.setProperty("borderless_fullscreen", Boolean.toString(borderlessFullscreen));
		try (Writer w = Files.newBufferedWriter(FILE)) {
			p.store(w, "Klin Boost. glint_distance, item_cap and sign_text_distance: 0 = off (vanilla)");
		} catch (IOException e) {
			System.err.println("[Klin Boost] config not saved: " + e);
		}
	}

	private static int number(Properties p, String key, int fallback) {
		try {
			return Math.max(0, Integer.parseInt(p.getProperty(key, "").trim()));
		} catch (NumberFormatException e) {
			return fallback;
		}
	}
}
