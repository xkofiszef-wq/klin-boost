package klinboost.gui;

import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import klinboost.Config;
import klinboost.NvidiaTerrain;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Klin Boost settings: one column of vanilla buttons and sliders (they bring hover, focus, keyboard, sounds and
 * narration), each with a one line tooltip. Changes apply at once; Done or Esc saves the file.
 */
public final class SettingsScreen extends Screen {
	private static final int ROW_WIDTH = 310, ROW_HEIGHT = 20;
	private final Screen parent;
	private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

	public SettingsScreen(Screen parent) {
		super(Component.translatable("klinboost.settings.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.layout.addTitleHeader(this.title, this.font);
		LinearLayout rows = this.layout.addToContents(LinearLayout.vertical().spacing(4));
		rows.addChild(this.toggle("smooth", Config.smoothFrames, v -> Config.smoothFrames = v));
		rows.addChild(this.slider("glint", 0, 64, 8, Config.glintDistance, v -> Config.glintDistance = v,
			v -> v == 0 ? Component.translatable("klinboost.settings.everywhere") : Component.translatable("klinboost.settings.blocks", v)));
		rows.addChild(this.slider("item_cap", 0, 3000, 100, Config.itemCap, v -> Config.itemCap = v,
			v -> v == 0 ? Component.translatable("klinboost.settings.no_limit") : Component.literal(Integer.toString(v))));
		rows.addChild(this.toggle("item_lod", Config.itemLod, v -> Config.itemLod = v));
		rows.addChild(this.toggle("effects", Config.farEffectParticles, v -> Config.farEffectParticles = v));
		rows.addChild(this.slider("names", 16, 64, 8, Config.nameTagDistance, v -> Config.nameTagDistance = v,
			v -> Component.translatable("klinboost.settings.blocks", v)));
		rows.addChild(this.slider("signs", 0, 64, 8, Config.signTextDistance, v -> Config.signTextDistance = v,
			v -> v == 0 ? Component.translatable("klinboost.settings.everywhere") : Component.translatable("klinboost.settings.blocks", v)));

		rows.addChild(this.toggle("hide_small", Config.hideSmall, v -> Config.hideSmall = v));
		rows.addChild(this.slider("far_be", 0, 128, 16, Config.farBlockEntities, v -> Config.farBlockEntities = v,
			v -> v == 0 ? Component.translatable("klinboost.settings.off") : Component.translatable("klinboost.settings.blocks", v)));
		rows.addChild(this.slider("particle_cap", 0, 6000, 500, Config.particleCap, v -> Config.particleCap = v,
			v -> v == 0 ? Component.translatable("klinboost.settings.no_limit") : Component.literal(Integer.toString(v))));

		rows.addChild(this.toggle("auto_fix", Config.autoFix, v -> Config.autoFix = v));
		rows.addChild(this.slider("auto_target", 30, 240, 10, Config.autoTarget, v -> Config.autoTarget = v,
			v -> Component.literal(v + " FPS")));
		rows.addChild(this.toggle("prof_hud", Config.profHud, v -> Config.profHud = v));

		CycleButton<Boolean> nvidia = this.toggle("nvidia", Config.nvidiaTerrain, NvidiaTerrain::toggle);
		if (!NvidiaTerrain.installed()) {
			nvidia.active = false; // Klin adds Nvidium only on GTX 16xx and RTX cards
			nvidia.setTooltip(Tooltip.create(Component.translatable("klinboost.settings.nvidia.missing")));
		}
		rows.addChild(nvidia);

		LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
		footer.addChild(Button.builder(Component.translatable("klinboost.settings.reset"), b -> {
			Config.reset();
			NvidiaTerrain.toggle(false);
			this.rebuildWidgets(); // every control shows the defaults again
		}).width(150).build());
		footer.addChild(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).width(150).build());

		this.layout.visitWidgets(this::addRenderableWidget);
		this.repositionElements();
	}

	@Override
	protected void repositionElements() {
		this.layout.arrangeElements();
	}

	@Override
	public void removed() {
		Config.save(); // Done, Esc and leaving the screen any other way all keep the changes
	}

	@Override
	public void onClose() {
		//? if <26.2 {
		this.minecraft.setScreen(this.parent);
		//?} else {
		/*this.minecraft.gui.setScreen(this.parent);
		*///?}
	}

	private CycleButton<Boolean> toggle(String key, boolean value, java.util.function.Consumer<Boolean> set) {
		CycleButton<Boolean> b = CycleButton.onOffBuilder(value)
			.create(0, 0, ROW_WIDTH, ROW_HEIGHT, Component.translatable("klinboost.settings." + key), (button, v) -> set.accept(v));
		b.setTooltip(Tooltip.create(Component.translatable("klinboost.settings." + key + ".tip")));
		return b;
	}

	/** A slider over min..max in steps of step; text shows "Name: value" with value from label. */
	private AbstractSliderButton slider(String key, int min, int max, int step, int initial, IntConsumer set, IntFunction<Component> label) {
		Component name = Component.translatable("klinboost.settings." + key);
		int steps = (max - min) / step;
		AbstractSliderButton s = new AbstractSliderButton(0, 0, ROW_WIDTH, ROW_HEIGHT, Component.empty(), (double) (Math.clamp(initial, min, max) - min) / (max - min)) {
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
