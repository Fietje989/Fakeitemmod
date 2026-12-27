package de.fakeitem.mixin;

import de.fakeitem.FakeItemClient;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class BlockInteractionMixin {
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void fakeitem$blockPlace(LocalPlayer player, InteractionHand hand, BlockHitResult hitResult,
                                     CallbackInfoReturnable<InteractionResult> cir) {
        if (hand == InteractionHand.MAIN_HAND && FakeItemClient.isFakeSelected()) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }

    @Inject(method = "useItem", at = @At("HEAD"), cancellable = true)
    private void fakeitem$blockUse(LocalPlayer player, InteractionHand hand,
                                    CallbackInfoReturnable<InteractionResult> cir) {
        if (hand == InteractionHand.MAIN_HAND && FakeItemClient.isFakeSelected()) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }

    @Inject(method = "continueDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void fakeitem$blockBreak(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (FakeItemClient.isFakeSelected()) {
            cir.setReturnValue(false);
        }
    }
}
