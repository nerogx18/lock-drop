package de.itemlock;

import com.mojang.blaze3d.platform.InputConstants;
import de.itemlock.mixin.ContainerScreenAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ItemLockClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("itemlock");
	public static KeyMapping menuKey;

	@Override
	public void onInitializeClient() {
		LockManager.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("itemlock", "main"));
		menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.itemlock.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_L, category));

		// Muss vor Minecrafts eigener Tastenabfrage laufen, siehe openMenuIfPressed.
		ClientTickEvents.START_CLIENT_TICK.register(ItemLockClient::openMenuIfPressed);

		// L auf einem Item im Inventar oder in einer Kiste sperrt/entsperrt es direkt.
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof AbstractContainerScreen<?>) {
				ScreenKeyboardEvents.allowKeyPress(screen).register(ItemLockClient::allowContainerKey);
			}
		});
	}

	private static void openMenuIfPressed(Minecraft client) {
		boolean pressed = false;
		while (menuKey.consumeClick()) {
			pressed = true;
		}
		if (!pressed || client.player == null || client.screen != null) {
			return;
		}
		// L ist in Minecraft auch "Fortschritte": den Tastendruck dort verwerfen.
		if (client.options.keyAdvancements.same(menuKey)) {
			while (client.options.keyAdvancements.consumeClick()) {
				// verwerfen
			}
		}
		client.setScreen(new ItemLockScreen());
	}

	private static boolean allowContainerKey(Screen screen, KeyEvent event) {
		if (!menuKey.matches(event) || isTyping(screen)) {
			return true;
		}
		Slot slot = ((ContainerScreenAccessor) screen).itemlock$getHoveredSlot();
		if (slot == null || !slot.hasItem()) {
			return true;
		}
		ItemStack stack = slot.getItem();
		boolean locked = LockManager.toggle(stack);
		LockManager.message(locked ? "itemlock.locked" : "itemlock.unlocked", stack);
		return false;
	}

	/** Im Amboss oder in der Kreativ-Suche soll "l" ganz normal getippt werden. */
	private static boolean isTyping(Screen screen) {
		for (GuiEventListener child : screen.children()) {
			if (child instanceof EditBox box && box.canConsumeInput()) {
				return true;
			}
		}
		return false;
	}
}
