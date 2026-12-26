package klinboost.gui;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import klinboost.Config;
import klinboost.NvidiaTerrain;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Klin Boost settings in the look of the vanilla video settings: a scrolling list in two columns with section
 * headers, vanilla buttons and sliders (hover, focus, keyboard, sounds, narration) and a one line tooltip on each.
 * Changes apply at once; Done or Esc saves the file.
 */
public final class SettingsScreen extends OptionsSubScreen {
	private static final int WIDTH = 150, HEIGHT = 20; // the width of a vanilla option button

	public SettingsScreen(Screen parent) {
		super(parent, Minecraft.getInstance().options, Component.translatable("klinboost.settings.title"));
	}

	@Override
	protected void addOptions() {
		this.list.addHeader(Component.translatable("klinboost.settings.section.frames"));
		CycleButton<Boolean> nvidia = this.toggle("nvidia", Config.nvidiaTerrain, NvidiaTerrain::toggle);
		if (!NvidiaTerrain.installed()) {
			nvidia.active = false; // Klin adds Nvidium only on GTX 16xx and RTX cards
			nvidia.setTooltip(Tooltip.create(Component.translatable("klinboost.settings.nvidia.missing")));
		}
		this.list.addSmall(List.<AbstractWidget>of(
			this.toggle("smooth", Config.smoothFrames, v -> Config.smoothFrames = v),
			this.toggle("auto_fix", Config.autoFix, v -> Config.autoFix = v),
			this.slider("auto_target", 30, 240, 10, Config.autoTarget, v -> Config.autoTarget = v, v -> Component.literal(Integer.toString(v))),
			this.toggle("prof_hud", Config.profHud, v -> Config.profHud = v),
			nvidia));

		this.list.addHeader(Component.translatable("klinboost.settings.section.items"));
		this.list.addSmall(List.<AbstractWidget>of(
			this.slider("glint", 0, 64, 8, Config.glintDistance, v -> Config.glintDistance = v,
				v -> v == 0 ? Component.translatable("klinboost.settings.everywhere") : Component.translatable("klinboost.settings.blocks", v)),
			this.slider("item_cap", 0, 3000, 100, Config.itemCap, v -> Config.itemCap = v,
				v -> v == 0 ? Component.translatable("klinboost.settings.no_limit") : Component.literal(Integer.toString(v))),
			this.toggle("item_lod", Config.itemLod, v -> Config.itemLod = v),
			this.slider("particle_cap", 0, 6000, 500, Config.particleCap, v -> Config.particleCap = v,
				v -> v == 0 ? Component.translatable("klinboost.settings.no_limit") : Component.literal(Integer.toString(v))),
			this.toggle("effects", Config.farEffectParticles, v -> Config.farEffectParticles = v)));

		this.list.addHeader(Component.translatable("klinboost.settings.section.distances"));
		this.list.addSmall(List.<AbstractWidget>of(
			this.slider("names", 16, 64, 8, Config.nameTagDistance, v -> Config.nameTagDistance = v,
				v -> Component.translatable("klinboost.settings.blocks", v)),
			this.slider("signs", 0, 64, 8, Config.signTextDistance, v -> Config.signTextDistance = v,
				v -> v == 0 ? Component.translatable("klinboost.settings.everywhere") : Component.translatable("klinboost.settings.blocks", v)),
			this.slider("far_be", 0, 128, 16, Config.farBlockEntities, v -> Config.farBlockEntities = v,
				v -> v == 0 ? Component.translatable("klinboost.settings.off") : Component.translatable("klinboost.settings.blocks", v)),
			this.toggle("hide_small", Config.hideSmall, v -> Config.hideSmall = v)));
		//? if <26.3 {

		this.list.addHeader(Component.translatable("klinboost.settings.section.window"));
		this.list.addSmall(List.<AbstractWidget>of(this.toggle("borderless", Config.borderlessFullscreen, v -> Config.borderlessFullscreen = v)));
		//?}
	}

	@Override
	protected void addFooter() {
		LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
		footer.addChild(Button.builder(Component.translatable("klinboost.settings.reset"), b -> {
			Config.reset();
			NvidiaTerrain.toggle(false);
			this.rebuildWidgets(); // every control shows the defaults again
		}).width(WIDTH).build());
		footer.addChild(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).width(WIDTH).build());
	}

	@Override
	public void removed() {
		super.removed();
		Config.save(); // Done, Esc and leaving the screen any other way all keep the changes
	}

	private CycleButton<Boolean> toggle(String key, boolean value, java.util.function.Consumer<Boolean> set) {
		CycleButton<Boolean> b = CycleButton.onOffBuilder(value)
			.create(0, 0, WIDTH, HEIGHT, Component.translatable("klinboost.settings." + key), (button, v) -> set.accept(v));
		b.setTooltip(Tooltip.create(Component.translatable("klinboost.settings." + key + ".tip")));
		return b;
	}

	/** A slider over min..max in steps of step; text shows "Name: value" with value from label. */
	private AbstractSliderButton slider(String key, int min, int max, int step, int initial, IntConsumer set, IntFunction<Component> label) {
		Component name = Component.translatable("klinboost.settings." + key);
		int steps = (max - min) / step;
		AbstractSliderButton s = new AbstractSliderButton(0, 0, WIDTH, HEIGHT, Component.empty(), (double) (Math.clamp(initial, min, max) - min) / (max - min)) {
			private int current = Math.clamp(initial, min, max);

			{
				this.updateMessage();
			}

			@Override
			protected void updateMessage() {
				this.setMessage(CommonComponents.optionNameValue(name, label.apply(this.current)));
			}

			@Override
			protected void applyValue() {
				this.current = min + (int) Math.round(this.value * steps) * step;
				set.accept(this.current);
			}
		};
		s.setTooltip(Tooltip.create(Component.translatable("klinboost.settings." + key + ".tip")));
		return s;
	}
}
