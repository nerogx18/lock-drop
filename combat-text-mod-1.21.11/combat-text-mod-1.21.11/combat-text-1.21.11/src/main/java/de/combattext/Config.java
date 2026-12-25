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
	/** Regler für die Zeitspanne: 0,5 bis 10 Sekunden, in halben Sekunden. */
	public static final int MIN_WINDOW = 1;
	public static final int MAX_WINDOW = 20;
	private static Config instance = new Config();

	public boolean stunSlam = true;
	public boolean triplePop = true;
	public boolean showName = true;
	public String stunText = "STUN SLAM";
	public String tripleText = "TRIPLE TAP";
	public String name = "NeroGX";
	/** 1 = klein, 2 = mittel, 3 = groß */
	public int size = 2;
	public int seconds = 2;
	/** Vom ersten bis zum dritten Pop, in halben Sekunden (6 = 3,0 Sekunden). */
	public int tripleWindowHalfSeconds = 6;
	/** Stand der gespeicherten Datei, 0 = vor Version 1.1.0. */
	private int fileVersion;

	public static Config get() {
		return instance;
	}

	public long tripleWindowTicks() {
		return tripleWindowHalfSeconds * 10L;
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
			instance.fileVersion = 1;
			Files.createDirectories(FILE.getParent());
			Files.writeString(FILE, GSON.toJson(instance));
		} catch (IOException e) {
			CombatTextClient.LOGGER.error("Konnte {} nicht speichern", FILE, e);
		}
	}

	private void repair() {
		if (stunText == null) stunText = "STUN SLAM";
		// Bis 1.0.0 hieß der Standardtext TRIPLE POP.
		if (tripleText == null || fileVersion < 1 && tripleText.equals("TRIPLE POP")) tripleText = "TRIPLE TAP";
		if (name == null) name = "NeroGX";
		size = Math.max(1, Math.min(3, size));
		tripleWindowHalfSeconds = Math.max(MIN_WINDOW, Math.min(MAX_WINDOW, tripleWindowHalfSeconds));
		seconds = Math.max(1, Math.min(5, seconds));
	}
}
