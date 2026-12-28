package dev.grasp.mixin;

import dev.grasp.Holds;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Server-side lock: drops everything a held player sends, even from a hacked client. */
@Mixin(ServerPlayNetworkHandler.class)
public class NetworkLockMixin {
    @Shadow public ServerPlayerEntity player;

    @Inject(method = {
            "onPlayerMove", "onPlayerInput", "onVehicleMove", "onBoatPaddleState", "onClientCommand",
            "onPlayerAction", "onPlayerInteractBlock", "onPlayerInteractItem", "onPlayerInteractEntity",
            "onHandSwing", "onUpdateSelectedSlot", "onClickSlot", "onButtonClick", "onCraftRequest",
            "onCreativeInventoryAction", "onPickItemFromBlock", "onPickItemFromEntity",
            "onBundleItemSelected", "onSpectatorTeleport", "onCommandExecution",
            "onChatCommandSigned",
            "onUpdatePlayerAbilities"
    }, at = @At("HEAD"), cancellable = true)
    private void grasp$lock(CallbackInfo ci) {
        if (Holds.isHeld(player)) ci.cancel();
    }
}
