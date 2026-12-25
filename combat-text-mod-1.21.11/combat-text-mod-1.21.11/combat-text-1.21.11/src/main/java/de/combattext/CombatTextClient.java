package de.combattext;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CombatTextClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("combattext");
	private static final int EVENT_DEATH = 3;
	private static final int EVENT_TOTEM = 35;
	private static final CombatTracker TRACKER = new CombatTracker();
	private static long tick;

	@Override
	public void onInitializeClient() {
		Config.load();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			tick++;
			if (client.player == null) {
				TRACKER.clear();
			}
		});

		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			// Im Einzelspieler meldet sich auch der eingebaute Server, der zählt nicht.
			if (level.isClientSide() && player == Minecraft.getInstance().player && !player.isSpectator()) {
				onAttack(player, entity);
			}
			return InteractionResult.PASS;
		});

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("combattext", "popup"), (graphics, delta) -> {
			// Im Einstellungsmenü zeichnet das Menü selbst die Vorschau.
			if (!(Minecraft.getInstance().screen instanceof ConfigScreen)) {
				Popup.draw(graphics);
			}
		});
	}

	private static void onAttack(Player me, Entity entity) {
		if (isCrystal(entity)) {
			TRACKER.crystalHit(entity.getId(), entity.getX(), entity.getY(), entity.getZ(), tick);
			return;
		}
		if (!(entity instanceof Player target)) {
			return;
		}
		Item weapon = me.getMainHandItem().getItem();
		if (isAxe(weapon)) {
			if (target.isUsingItem() && target.getUseItem().getItem() == Items.SHIELD) {
				TRACKER.axeHitOnShield(target.getUUID(), tick);
			}
		} else if (weapon == Items.MACE
				&& TRACKER.maceHit(target.getUUID(), me.fallDistance, tick)
				&& Config.get().stunSlam) {
			Popup.showStunSlam();
		}
	}

	/** Vom Server: Eine Entity hat Schaden bekommen. */
	public static void onDamage(int entityId, int directEntityId) {
		Minecraft client = Minecraft.getInstance();
		if (client.level != null && client.level.getEntity(entityId) instanceof Player target) {
			TRACKER.damaged(target.getUUID(), directEntityId, tick);
		}
	}

	/** Vom Server: Totem-Pop oder Tod. */
	public static void onEntityEvent(Entity entity, int event) {
		if (!(entity instanceof Player target) || target == Minecraft.getInstance().player) {
			return;
		}
		if (event == EVENT_DEATH) {
			TRACKER.died(target.getUUID());
		} else if (event == EVENT_TOTEM
				&& TRACKER.popped(target.getUUID(), target.getX(), target.getY(), target.getZ(), tick, Config.get().tripleWindowTicks())
				&& Config.get().triplePop) {
			Popup.showTriplePop();
		}
	}

	private static boolean isCrystal(Entity entity) {
		return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString().equals("minecraft:end_crystal");
	}

	private static boolean isAxe(Item item) {
		// "diamond_axe" ja, "diamond_pickaxe" nein
		return BuiltInRegistries.ITEM.getKey(item).toString().endsWith("_axe");
	}
}
