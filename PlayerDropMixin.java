package de.fakeitem.mixin;

import de.fakeitem.FakeItemClient;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public class PlayerDropMixin {
    @Inject(method = "drop", at = @At("HEAD"), cancellable = true)
    private void fakeitem$blockDropKey(boolean fullStack, CallbackInfoReturnable<Boolean> cir) {
        if (FakeItemClient.isFakeSelected()) {
            cir.setReturnValue(false);
        }
    }
}
