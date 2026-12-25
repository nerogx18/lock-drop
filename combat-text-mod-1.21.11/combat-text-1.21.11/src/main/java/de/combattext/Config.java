package de.combattext;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Einstellungen, gespeichert in config/combattext.json. */
public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("combattext.json");
	private static Config instance = new Config();

	public boolean stunSlam = true;
	public boolean triplePop = true;
	public boolean showName = true;
	public String stunText = "STUN SLAM";
	public String tripleText = "TRIPLE POP";
	public String name = "NeroGX";
	/** 1 = klein, 2 = mittel, 3 = groß */
	public int size = 2;
	public int seconds = 2;

	public static Config get() {
		return instance;
	}

	public static void load() {
		if (!Files.exists(FILE)) {
			return;
		}
		try {
			Config loaded = GSON.fromJson(Files.readString(FILE), Config.class);
			if (loaded != null) {
				loaded.repair();
				instance = loaded;
			}
		} catch (IOException | RuntimeException e) {
			CombatTextClient.LOGGER.error("Konnte {} nicht lesen", FILE, e);
		}
	}

	public static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			Files.writeString(FILE, GSON.toJson(instance));
		} catch (IOException e) {
			CombatTextClient.LOGGER.error("Konnte {} nicht speichern", FILE, e);
		}
	}

	private void repair() {
		if (stunText == null) stunText = "STUN SLAM";
		if (tripleText == null) tripleText = "TRIPLE POP";
		if (name == null) name = "NeroGX";
		size = Math.max(1, Math.min(3, size));
		seconds = Math.max(1, Math.min(5, seconds));
	}
}
