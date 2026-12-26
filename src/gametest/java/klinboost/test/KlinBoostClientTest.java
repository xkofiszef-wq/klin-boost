package klinboost.test;

import klinboost.Config;
import klinboost.gui.SettingsScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * Test only. Turns every Klin Boost patch on, joins a world with armoured zombies, dropped items, XP and chests, and
 * shoots the scene and the settings screen. Getting to the end means the mixins applied and rendering did not crash.
 */
public class KlinBoostClientTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (System.getProperty("klinui") != null || System.getProperty("klinshots") != null) {
			return;
		}
		context.runOnClient(client -> client.options.getSoundSourceOptionInstance(net.minecraft.sounds.SoundSource.MASTER).set(0.0));
		Config.smoothFrames = true;
		Config.autoFix = true;
		Config.profHud = true;
		Config.hideSmall = true;
		Config.farBlockEntities = 16;
		Config.particleCap = 200;
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			context.waitTicks(200);
			TestServerContext server = singleplayer.getServer();
			server.runCommand("gamemode creative @p");
			for (int i = 0; i < 40; i++) {
				server.runCommand(String.format(java.util.Locale.ROOT,
					"execute at @p run summon zombie ~%d ~ ~%d {NoAI:1b,PersistenceRequired:1b,equipment:{head:{id:\"minecraft:diamond_helmet\",count:1,components:{\"minecraft:enchantments\":{\"minecraft:protection\":3}}},chest:{id:\"minecraft:netherite_chestplate\",count:1,components:{\"minecraft:enchantments\":{\"minecraft:protection\":3}}}}}",
					i % 8 * 2 - 7, 3 + i / 8 * 2));
			}
			for (int i = 0; i < 30; i++) {
				server.runCommand(String.format(java.util.Locale.ROOT, "execute at @p run summon item ~%d ~ ~-3 {Item:{id:\"minecraft:diamond_sword\",count:1,components:{\"minecraft:enchantments\":{\"minecraft:sharpness\":5}}}}", i - 15));
			}
			server.runCommand("execute at @p run summon experience_orb ~ ~ ~-5 {Value:5}");
			server.runCommand("execute at @p run setblock ~3 ~ ~-6 chest");
			server.runCommand("execute at @p run setblock ~-3 ~ ~-6 oak_sign");
			server.runCommand("execute at @p run particle flame ~ ~1 ~4 2 1 2 0.01 300");
			context.waitTicks(100);
			context.takeScreenshot("klinboost_crowd");
			context.setScreen(() -> new SettingsScreen(null));
			context.waitTicks(10);
			context.takeScreenshot("klinboost_settings");
			context.setScreen(() -> null);
			context.waitTicks(40);
			context.takeScreenshot("klinboost_after");
		}
	}
}
