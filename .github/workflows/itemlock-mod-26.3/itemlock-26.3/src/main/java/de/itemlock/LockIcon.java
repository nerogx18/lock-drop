package de.itemlock;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Zeichnet Rahmen und kleines Schloss über ein 16x16-Item. */
public final class LockIcon {
	private static final int RED = 0xFFFF3B3B;
	private static final int DARK = 0xFF3A0000;

	private LockIcon() {
	}

	public static void draw(GuiGraphicsExtractor graphics, int x, int y) {
		graphics.fill(x, y, x + 16, y + 1, RED);
		graphics.fill(x, y + 15, x + 16, y + 16, RED);
		graphics.fill(x, y + 1, x + 1, y + 15, RED);
		graphics.fill(x + 15, y + 1, x + 16, y + 15, RED);

		// Schloss oben links: Hintergrund, Bügel, Körper
		graphics.fill(x, y, x + 7, y + 8, DARK);
		graphics.fill(x + 2, y + 1, x + 5, y + 2, RED);
		graphics.fill(x + 2, y + 2, x + 3, y + 4, RED);
		graphics.fill(x + 4, y + 2, x + 5, y + 4, RED);
		graphics.fill(x + 1, y + 4, x + 6, y + 7, RED);
	}
}
