package dev.grasp.client.mixin;

import dev.grasp.client.GraspClient;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class ClientInputMixin {
    @Inject(method = "handleInputEvents", at = @At("HEAD"), cancellable = true)
    private void grasp$actions(CallbackInfo ci) {
        if (GraspClient.locked) ci.cancel();
    }
}
