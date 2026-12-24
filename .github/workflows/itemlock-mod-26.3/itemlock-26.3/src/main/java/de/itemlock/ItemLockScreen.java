package de.itemlock;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Auswahlmenü. Reihenfolge: gesperrte Items, eigenes Inventar, alle anderen. */
public final class ItemLockScreen extends Screen {
	private static final int CELL = 18;
	private static final int GRID_TOP = 48;

	private final List<ItemStack> allItems = new ArrayList<>();
	private final List<ItemStack> shown = new ArrayList<>();
	private String query = "";
	private boolean onlyLocked;
	private EditBox search;
	private int columns;
	private int rows;
	private int gridLeft;
	private int scrollRow;
	private double lastMouseX;
	private double lastMouseY;

	public ItemLockScreen() {
		super(Component.translatable("itemlock.title"));
	}

	@Override
	protected void init() {
		columns = Math.max(1, Math.min(18, (width - 40) / CELL));
		rows = Math.max(1, (height - GRID_TOP - 24) / CELL);
		gridLeft = (width - columns * CELL) / 2;

		if (allItems.isEmpty()) {
			collectItems();
		}

		int gridWidth = columns * CELL;
		int buttonWidth = Math.min(110, gridWidth / 2);
		search = new EditBox(font, gridLeft, 22, gridWidth - buttonWidth - 4, 20,
				Component.translatable("itemlock.search"));
		search.setHint(Component.translatable("itemlock.search"));
		search.setValue(query);
		search.setResponder(text -> {
			query = text;
			scrollRow = 0;
			refresh();
		});
		addRenderableWidget(search);

		addRenderableWidget(Button.builder(filterLabel(), button -> {
			onlyLocked = !onlyLocked;
			button.setMessage(filterLabel());
			scrollRow = 0;
			refresh();
		}).bounds(gridLeft + gridWidth - buttonWidth, 22, buttonWidth, 20).build());

		refresh();
	}

	/** Suchfeld nicht automatisch fokussieren, sonst würde L dort hineintippen. */
	@Override
	protected void setInitialFocus() {
	}

	private Component filterLabel() {
		return Component.translatable(onlyLocked ? "itemlock.filter.locked" : "itemlock.filter.all");
	}

	private void collectItems() {
		Set<Item> ordered = new LinkedHashSet<>();
		for (Item item : BuiltInRegistries.ITEM) {
			if (LockManager.isLocked(item.getDefaultInstance())) {
				ordered.add(item);
			}
		}
		if (minecraft.player != null) {
			Inventory inventory = minecraft.player.getInventory();
			for (int i = 0; i < inventory.getContainerSize(); i++) {
				ordered.add(inventory.getItem(i).getItem());
			}
		}
		for (Item item : BuiltInRegistries.ITEM) {
			ordered.add(item);
		}
		ordered.remove(Items.AIR);
		for (Item item : ordered) {
			allItems.add(item.getDefaultInstance());
		}
	}

	private void refresh() {
		String needle = query.trim().toLowerCase(Locale.ROOT);
		shown.clear();
		for (ItemStack stack : allItems) {
			if (onlyLocked && !LockManager.isLocked(stack)) {
				continue;
			}
			// Findet den Namen in der Spielsprache und die englische ID (z. B. "netherite").
			if (needle.isEmpty()
					|| stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(needle)
					|| BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().contains(needle.replace(' ', '_'))) {
				shown.add(stack);
			}
		}
		scrollRow = Math.min(scrollRow, maxScroll());
	}

	private int maxScroll() {
		int totalRows = (shown.size() + columns - 1) / columns;
		return Math.max(0, totalRows - rows);
	}

	private ItemStack itemAt(double mouseX, double mouseY) {
		if (mouseX < gridLeft || mouseY < GRID_TOP) {
			return ItemStack.EMPTY;
		}
		int column = (int) (mouseX - gridLeft) / CELL;
		int row = (int) (mouseY - GRID_TOP) / CELL;
		int index = (scrollRow + row) * columns + column;
		if (column >= columns || row >= rows || index >= shown.size()) {
			return ItemStack.EMPTY;
		}
		return shown.get(index);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		lastMouseX = mouseX;
		lastMouseY = mouseY;

		graphics.centeredText(font, title, width / 2, 8, 0xFFFFFFFF);
		graphics.fill(gridLeft - 2, GRID_TOP - 2, gridLeft + columns * CELL + 2, GRID_TOP + rows * CELL + 2, 0xA0000000);

		ItemStack hovered = itemAt(mouseX, mouseY);
		int first = scrollRow * columns;
		int last = Math.min(shown.size(), first + rows * columns);
		for (int i = first; i < last; i++) {
			ItemStack stack = shown.get(i);
			int x = gridLeft + (i - first) % columns * CELL + 1;
			int y = GRID_TOP + (i - first) / columns * CELL + 1;
			if (stack == hovered) {
				graphics.fill(x, y, x + 16, y + 16, 0x60FFFFFF);
			}
			graphics.item(stack, x, y);
			if (LockManager.isLocked(stack)) {
				LockIcon.draw(graphics, x, y);
			}
		}

		if (shown.isEmpty()) {
			graphics.centeredText(font, Component.translatable("itemlock.empty"), width / 2, GRID_TOP + 10, 0xFFAAAAAA);
		}

		int maxScroll = maxScroll();
		if (maxScroll > 0) {
			int trackX = gridLeft + columns * CELL + 4;
			int trackHeight = rows * CELL;
			int barHeight = Math.max(8, trackHeight * rows / (rows + maxScroll));
			int barY = GRID_TOP + (trackHeight - barHeight) * scrollRow / maxScroll;
			graphics.fill(trackX, GRID_TOP, trackX + 4, GRID_TOP + trackHeight, 0xA0000000);
			graphics.fill(trackX, barY, trackX + 4, barY + barHeight, 0xFFAAAAAA);
		}

		graphics.centeredText(font, Component.translatable("itemlock.help"), width / 2, height - 14, 0xFFAAAAAA);

		if (!hovered.isEmpty()) {
			graphics.setTooltipForNextFrame(font, hovered, mouseX, mouseY);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		ItemStack stack = itemAt(event.x(), event.y());
		if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && !stack.isEmpty()) {
			setFocused(null);
			LockManager.toggle(stack);
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		scrollRow = Math.max(0, Math.min(maxScroll(), scrollRow - (int) Math.signum(scrollY)));
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (!search.canConsumeInput() && ItemLockClient.menuKey.matches(event)) {
			ItemStack stack = itemAt(lastMouseX, lastMouseY);
			if (stack.isEmpty()) {
				onClose();
			} else {
				LockManager.toggle(stack);
			}
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
