package de.itemlock.mixin;

import de.itemlock.LockManager;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Das Kreativ-Inventar droppt über einen eigenen Weg. */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeScreenMixin {
	@Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
	private void itemlock$blockDrop(Slot slot, int slotId, int button, ContainerInput type, CallbackInfo ci) {
		ItemStack dropped = ItemStack.EMPTY;
		if (slot == null) {
			if (type != ContainerInput.QUICK_CRAFT) {
				dropped = ((CreativeModeInventoryScreen) (Object) this).getMenu().getCarried();
			}
		} else if (type == ContainerInput.THROW) {
			dropped = slot.getItem();
		}
		if (LockManager.blockDrop(dropped)) {
			ci.cancel();
		}
	}
}
