package de.fakeitem.mixin;

import de.fakeitem.FakeItemClient;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public class ScreenClickMixin {
    @Inject(method = "handleInventoryMouseClick", at = @At("HEAD"), cancellable = true)
    private void fakeitem$blockClick(int containerId, int slotNum, int buttonNum, ClickType clickType,
                                     Player player, CallbackInfo ci) {
        if (player == null || slotNum < 0) return;
        if (player.containerMenu != null && slotNum < player.containerMenu.slots.size()) {
            Slot slot = player.containerMenu.getSlot(slotNum);
            if (slot != null && slot.container == player.getInventory()
                && FakeItemClient.hasFakeAt(slot.getContainerSlot())) {
                ci.cancel();
            }
        }
    }
}
