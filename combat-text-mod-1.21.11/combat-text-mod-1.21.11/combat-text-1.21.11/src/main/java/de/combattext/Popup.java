package de.combattext;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Der Schriftzug oben in der Mitte: kurz aufploppen, stehen bleiben, ausblenden. */
public final class Popup {
	private static final int GOLD = 0xFFAA00;
	private static final int PINK = 0xFF55FF;
	private static final int WHITE = 0xFFFFFF;
	private static final long POP_IN_MS = 150;
	private static final long FADE_MS = 400;
	private static final int TOP = 24;

	private static String text = "";
	private static int color;
	private static long startedAt;
	private static boolean active;

	private Popup() {
	}

	public static void showStunSlam() {
		show(Config.get().stunText, GOLD);
	}

	public static void showTriplePop() {
		show(Config.get().tripleText, PINK);
	}

	private static void show(String newText, int newColor) {
		text = newText;
		color = newColor;
		startedAt = System.nanoTime();
		active = true;
	}

	public static void draw(GuiGraphics graphics) {
		if (!active) {
			return;
		}
		Config config = Config.get();
		long age = (System.nanoTime() - startedAt) / 1_000_000L;
		long total = config.seconds * 1000L;
		if (age >= total) {
			active = false;
			return;
		}
		int alpha = (int) Math.min(255, 255 * (total - age) / FADE_MS);
		if (alpha < 8) {
			return;
		}
		// Startet 60 % größer und schrumpft schnell auf die normale Größe.
		float pop = age < POP_IN_MS ? 1.6F - 0.6F * age / POP_IN_MS : 1.0F;
		float titleScale = 1.0F + config.size;

		drawLine(graphics, text, TOP, titleScale, pop, alpha << 24 | color);
		if (config.showName && !config.name.isBlank()) {
			int nameY = TOP + Math.round(9 * titleScale) + 2;
			drawLine(graphics, "by " + config.name, nameY, 0.5F + config.size * 0.5F, 1.0F, alpha << 24 | WHITE);
		}
	}

	private static void drawLine(GuiGraphics graphics, String line, int y, float scale, float pop, int argb) {
		Font font = Minecraft.getInstance().font;
		int width = Math.max(1, font.width(line));
		// Lange Texte verkleinern, damit sie ins Bild passen.
		float fitted = Math.min(scale, (graphics.guiWidth() - 10) / (float) width) * pop;
		graphics.pose().pushMatrix();
		graphics.pose().translate(graphics.guiWidth() / 2.0F, y + 4.5F * scale);
		graphics.pose().scale(fitted, fitted);
		graphics.drawCenteredString(font, Component.literal(line), 0, -4, argb);
		graphics.pose().popMatrix();
	}
}
