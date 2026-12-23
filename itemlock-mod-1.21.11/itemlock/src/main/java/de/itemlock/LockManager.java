package de.itemlock;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Merkt sich die gesperrten Item-Arten und speichert sie in config/itemlock.json. */
public final class LockManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("itemlock.json");
	private static final Set<String> LOCKED = new TreeSet<>();

	private LockManager() {
	}

	private static String id(ItemStack stack) {
		return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
	}

	public static boolean isLocked(ItemStack stack) {
		return !stack.isEmpty() && LOCKED.contains(id(stack));
	}

	/** Sperrt oder entsperrt die Item-Art und gibt den neuen Zustand zurück. */
	public static boolean toggle(ItemStack stack) {
		String id = id(stack);
		boolean nowLocked = LOCKED.add(id);
		if (!nowLocked) {
			LOCKED.remove(id);
		}
		save();
		return nowLocked;
	}

	/** Prüft einen Drop-Versuch. true = Drop muss verhindert werden. */
	public static boolean blockDrop(ItemStack stack) {
		if (!isLocked(stack)) {
			return false;
		}
		message("itemlock.blocked", stack);
		return true;
	}

	public static void message(String key, ItemStack stack) {
		Minecraft client = Minecraft.getInstance();
		if (client.player != null) {
			client.player.displayClientMessage(Component.translatable(key, stack.getHoverName()), true);
		}
	}

	public static void load() {
		if (!Files.exists(FILE)) {
			return;
		}
		try {
			String[] ids = GSON.fromJson(Files.readString(FILE), String[].class);
			if (ids != null) {
				for (String id : ids) {
					if (id != null) {
						LOCKED.add(id);
					}
				}
			}
		} catch (IOException | RuntimeException e) {
			ItemLockClient.LOGGER.error("Konnte {} nicht lesen", FILE, e);
		}
	}

	private static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			Files.writeString(FILE, GSON.toJson(LOCKED));
		} catch (IOException e) {
			ItemLockClient.LOGGER.error("Konnte {} nicht speichern", FILE, e);
		}
	}
}
