package klinboost.test;

//? if >=26.2 && <26.4 {
/*import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

// Test only. A GUI screen that draws a lot: -Dklinui.blits full-screen textured layers and -Dklinui.texts strings per frame.
// Samples the FPS for 10 s and logs "KLINUI <label> ...". Run with -Dklinui=1.
public class UiBench implements FabricClientGameTest {
	private static final Identifier TEX = Identifier.withDefaultNamespace("textures/block/stone.png");

	private static final class Heavy extends Screen {
		private final int blits = Integer.getInteger("klinui.blits", 40), texts = Integer.getInteger("klinui.texts", 1500);

		Heavy() {
			super(Component.literal("bench"));
		}

		@Override
		public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partial) {
			for (int i = 0; i < this.blits; i++) {
				g.blit(RenderPipelines.GUI_TEXTURED, TEX, 0, 0, 0.0F, 0.0F, this.width, this.height, 16, 16, 16, 16);
			}
			for (int i = 0; i < this.texts; i++) {
				g.text(this.font, "Professions " + i, i % 40 * 24, i / 40 * 9 % this.height, 0xFFFFFFFF);
			}
		}
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!"1".equals(System.getProperty("klinui"))) {
			return;
		}
		context.runOnClient(client -> {
			client.options.enableVsync().set(false);
			client.options.framerateLimit().set(260);
			client.options.inactivityFpsLimit().set(net.minecraft.client.InactivityFpsLimit.MINIMIZED);
			client.options.getSoundSourceOptionInstance(net.minecraft.sounds.SoundSource.MASTER).set(0.0);
		});
		if (System.getProperty("klinui.pack") != null) {
			context.runOnClient(client -> {
				try {
					java.nio.file.Path src = java.nio.file.Path.of(System.getProperty("klinui.packsrc")), dst = client.gameDirectory.toPath().resolve("resourcepacks/testpack");
					try (var walk = java.nio.file.Files.walk(src)) {
						for (java.nio.file.Path p : (Iterable<java.nio.file.Path>) walk::iterator) {
							java.nio.file.Path t = dst.resolve(src.relativize(p).toString());
							if (java.nio.file.Files.isDirectory(p)) {
								java.nio.file.Files.createDirectories(t);
							} else {
								java.nio.file.Files.copy(p, t, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
							}
						}
					}
				} catch (java.io.IOException e) {
					throw new RuntimeException(e);
				}
				client.getResourcePackRepository().reload();
				client.getResourcePackRepository().setSelected(java.util.List.of("vanilla", System.getProperty("klinui.pack")));
				client.reloadResourcePacks();
			});
			context.waitTicks(400);
			System.out.println("KLINUI avail " + context.computeOnClient(client -> client.getResourcePackRepository().getAvailableIds().stream().filter(s -> s.contains("crus")).toList()) + " sel " + context.computeOnClient(client -> client.getResourcePackRepository().getSelectedIds().stream().filter(s -> s.contains("crus")).toList()));
		}
		context.setScreen(Heavy::new);
		context.waitTicks(100);
		long sum = 0;
		int n = 0;
		for (int i = 0; i < 10; i++) {
			context.waitTicks(20);
			sum += context.computeOnClient(client -> client.getFps());
			n++;
		}
		System.out.println("KLINUI " + System.getProperty("klinui.label", "?") + " backend=" + context.computeOnClient(client -> client.options.preferredGraphicsBackend().get()) + " fps avg " + sum / n);
		context.takeScreenshot("klinui_" + System.getProperty("klinui.label", "x"));
	}
}
*///?} else {
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

// The UI benchmark needs the 26.2 GUI API.
public class UiBench implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
	}
}
//?}
