package dev.grasp.mixin;

import dev.grasp.Holds;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.TeleportTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Blocks /tp, ender pearls and portals while held. */
@Mixin(ServerPlayerEntity.class)
public class TeleportLockMixin {
    @Inject(method = "teleportTo(Lnet/minecraft/world/TeleportTarget;)Lnet/minecraft/server/network/ServerPlayerEntity;",
            at = @At("HEAD"), cancellable = true)
    private void grasp$noTeleport(TeleportTarget target, CallbackInfoReturnable<ServerPlayerEntity> cir) {
        ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;
        if (Holds.isHeld(self) && self.isAlive()) cir.setReturnValue(self);
    }
}
