package de.itemlock.mixin;

import de.itemlock.LockIcon;
import de.itemlock.LockManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Zeigt das Schloss auf gesperrten Items im Inventar und in Kisten. */
@Mixin(AbstractContainerScreen.class)
public abstract class ContainerScreenMixin {
	@Shadow
	protected int leftPos;
	@Shadow
	protected int topPos;

	@Inject(method = "extractContents", at = @At("TAIL"))
	private void itemlock$drawLocks(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		for (Slot slot : ((AbstractContainerScreen<?>) (Object) this).getMenu().slots) {
			if (slot.isActive() && LockManager.isLocked(slot.getItem())) {
				LockIcon.draw(graphics, leftPos + slot.x, topPos + slot.y);
			}
		}
	}
}
