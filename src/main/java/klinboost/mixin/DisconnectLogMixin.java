package klinboost.mixin;

import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla never logs why a connection was dropped (kick, timeout, or you leaving); this puts the reason in latest.log. */
@Mixin(Connection.class)
public abstract class DisconnectLogMixin {
	@Inject(method = "disconnect(Lnet/minecraft/network/DisconnectionDetails;)V", at = @At("HEAD"))
	private void klin$logReason(DisconnectionDetails details, CallbackInfo ci) {
		System.out.println("[klinboost] connection closed, reason: " + details.reason().getString());
	}
}
