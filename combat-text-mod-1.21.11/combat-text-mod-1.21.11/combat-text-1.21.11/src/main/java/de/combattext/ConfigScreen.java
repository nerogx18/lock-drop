package de.combattext;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Einstellungen: links die Schalter, rechts die Texte. */
public final class ConfigScreen extends Screen {
	private static final int COLUMN = 150;
	private static final int GAP = 6;
	private static final int ROW = 24;

	private final Screen parent;

	public ConfigScreen(Screen parent) {
		super(Component.translatable("combattext.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		Config config = Config.get();
		int left = width / 2 - COLUMN - GAP / 2;
		int right = width / 2 + GAP / 2;
		int y = Math.max(26, height / 2 - 7 * ROW / 2);

		toggle(left, y, "combattext.stun", () -> config.stunSlam, () -> config.stunSlam = !config.stunSlam);
		textField(right, y, "combattext.stun", config.stunText, value -> config.stunText = value);
		y += ROW;
		toggle(left, y, "combattext.triple", () -> config.triplePop, () -> config.triplePop = !config.triplePop);
		textField(right, y, "combattext.triple", config.tripleText, value -> config.tripleText = value);
		y += ROW;
		toggle(left, y, "combattext.name", () -> config.showName, () -> config.showName = !config.showName);
		textField(right, y, "combattext.name", config.name, value -> config.name = value);
		y += ROW;
		addRenderableWidget(new WindowSlider(left, y, 2 * COLUMN + GAP));
		y += ROW;
		button(left, y, COLUMN,
				() -> Component.translatable("combattext.size", Component.translatable("combattext.size." + config.size)),
				() -> config.size = config.size % 3 + 1);
		button(right, y, COLUMN,
				() -> Component.translatable("combattext.duration", config.seconds),
				() -> config.seconds = config.seconds % 5 + 1);
		y += ROW;
		button(left, y, COLUMN,
				() -> Component.translatable("combattext.test", Component.translatable("combattext.stun")),
				Popup::showStunSlam);
		button(right, y, COLUMN,
				() -> Component.translatable("combattext.test", Component.translatable("combattext.triple")),
				Popup::showTriplePop);
		y += ROW;
		button(left, y, 2 * COLUMN + GAP, () -> Component.translatable("combattext.done"), this::onClose);
	}

	private void toggle(int x, int y, String key, BooleanSupplier state, Runnable flip) {
		button(x, y, COLUMN,
				() -> Component.translatable(state.getAsBoolean() ? "combattext.on" : "combattext.off", Component.translatable(key)),
				flip);
	}

	private void button(int x, int y, int buttonWidth, Supplier<Component> label, Runnable action) {
		addRenderableWidget(Button.builder(label.get(), button -> {
			action.run();
			button.setMessage(label.get());
		}).bounds(x, y, buttonWidth, 20).build());
	}

	private void textField(int x, int y, String key, String value, Consumer<String> onChange) {
		EditBox box = new EditBox(font, x, y, COLUMN, 20, Component.translatable(key));
		box.setMaxLength(32);
		box.setValue(value);
		box.setResponder(onChange);
		addRenderableWidget(box);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		graphics.drawCenteredString(font, title, width / 2, 8, 0xFFFFFFFF);
		Popup.draw(graphics);
	}

	@Override
	public void removed() {
		Config.save();
		super.removed();
	}

	@Override
	public void onClose() {
		Minecraft.getInstance().setScreen(parent);
	}

	/** Zeitspanne, in der die drei Kristall-Pops passieren müssen. */
	private static final class WindowSlider extends AbstractSliderButton {
		private static final int STEPS = Config.MAX_WINDOW - Config.MIN_WINDOW;

		WindowSlider(int x, int y, int sliderWidth) {
			super(x, y, sliderWidth, 20, Component.empty(),
					(Config.get().tripleWindowHalfSeconds - Config.MIN_WINDOW) / (double) STEPS);
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			String seconds = String.format(Locale.ROOT, "%.1f", Config.get().tripleWindowHalfSeconds / 2.0);
			setMessage(Component.translatable("combattext.window", seconds));
		}

		@Override
		protected void applyValue() {
			Config.get().tripleWindowHalfSeconds = Config.MIN_WINDOW + (int) Math.round(value * STEPS);
		}
	}
}
