package de.itemlock.mixin;

import de.itemlock.LockManager;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Q auf einem Slot im Inventar und das Rauswerfen per Klick neben das Fenster. */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
	private static final int ITEMLOCK_OUTSIDE = -999;

	@Inject(method = "handleInventoryMouseClick", at = @At("HEAD"), cancellable = true)
	private void itemlock$blockDrop(int containerId, int slotId, int button, ClickType type, Player player, CallbackInfo ci) {
		AbstractContainerMenu menu = player.containerMenu;
		ItemStack dropped = ItemStack.EMPTY;
		if (slotId == ITEMLOCK_OUTSIDE) {
			// QUICK_CRAFT nutzt -999 auch, das ist aber nur das Verteilen per Ziehen.
			if (type != ClickType.QUICK_CRAFT) {
				dropped = menu.getCarried();
			}
		} else if (type == ClickType.THROW && slotId >= 0 && slotId < menu.slots.size()) {
			dropped = menu.slots.get(slotId).getItem();
		}
		if (LockManager.blockDrop(dropped)) {
			ci.cancel();
		}
	}
}
