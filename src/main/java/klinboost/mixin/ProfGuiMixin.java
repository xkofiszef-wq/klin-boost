package klinboost.mixin;

import java.util.List;
import klinboost.Config;
import klinboost.Prof;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
//? if <26.1.2 {
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
//?} else if <26.2 {
/*import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Times the HUD and, with prof_hud, draws the frame-time panel in the top right corner. */
//? if <26.2 {
@Mixin(Gui.class)
//?} else {
/*@Mixin(Hud.class)
*///?}
public abstract class ProfGuiMixin {
	//? if <26.1.2 {
	@Inject(method = "render", at = @At("HEAD"))
	private void klin$start(GuiGraphics g, DeltaTracker tracker, CallbackInfo ci) {
	//?} else if <26.4 {
	/*@Inject(method = "extractRenderState", at = @At("HEAD"))
	private void klin$start(GuiGraphicsExtractor g, DeltaTracker tracker, CallbackInfo ci) {
	*///?} else {
	/*@Inject(method = "extractRenderState", at = @At("HEAD"))
	private void klin$start(GuiGraphicsExtractor g, CallbackInfo ci) {
	*///?}
		Prof.begin(Prof.GUI);
	}

	//? if <26.1.2 {
	@Inject(method = "render", at = @At("RETURN"))
	private void klin$end(GuiGraphics g, DeltaTracker tracker, CallbackInfo ci) {
	//?} else if <26.4 {
	/*@Inject(method = "extractRenderState", at = @At("RETURN"))
	private void klin$end(GuiGraphicsExtractor g, DeltaTracker tracker, CallbackInfo ci) {
	*///?} else {
	/*@Inject(method = "extractRenderState", at = @At("RETURN"))
	private void klin$end(GuiGraphicsExtractor g, CallbackInfo ci) {
	*///?}
		Prof.end(Prof.GUI);
		//? if <26.2 {
		if (!Config.profHud || Minecraft.getInstance().options.hideGui) {
		//?} else {
		/*if (!Config.profHud || Minecraft.getInstance().gui.hud.isHidden()) {
		*///?}
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		List<String> lines = Prof.lines();
		int w = 0;
		for (String s : lines) {
			w = Math.max(w, mc.font.width(s));
		}
		int x = g.guiWidth() - w - 6, y = 4;
		g.fill(x - 3, y - 2, x + w + 3, y + lines.size() * 10 + 1, 0x90000000);
		for (String s : lines) {
			//? if <26.1.2 {
			g.drawString(mc.font, s, x, y, 0xFFFFFFFF);
			//?} else {
			/*g.text(mc.font, s, x, y, 0xFFFFFFFF);
			*///?}
			y += 10;
		}
	}
}
