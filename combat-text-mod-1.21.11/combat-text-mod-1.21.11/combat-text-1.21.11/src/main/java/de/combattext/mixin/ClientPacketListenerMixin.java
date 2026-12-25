package de.combattext.mixin;

import de.combattext.CombatTextClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Minecraft ruft diese Methoden erst im Netzwerk-Thread und dann noch einmal im Spiel-Thread auf.
 * Nur der zweite Aufruf zählt, sonst würde jeder Pop doppelt gezählt.
 */
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
	@Inject(method = "handleDamageEvent", at = @At("HEAD"))
	private void combattext$onDamage(ClientboundDamageEventPacket packet, CallbackInfo ci) {
		if (Minecraft.getInstance().isSameThread()) {
			CombatTextClient.onDamage(packet.entityId(), packet.sourceDirectId());
		}
	}

	@Inject(method = "handleEntityEvent", at = @At("HEAD"))
	private void combattext$onEntityEvent(ClientboundEntityEventPacket packet, CallbackInfo ci) {
		Minecraft client = Minecraft.getInstance();
		if (client.isSameThread() && client.level != null) {
			Entity entity = packet.getEntity(client.level);
			if (entity != null) {
				CombatTextClient.onEntityEvent(entity, packet.getEventId());
			}
		}
	}
}
