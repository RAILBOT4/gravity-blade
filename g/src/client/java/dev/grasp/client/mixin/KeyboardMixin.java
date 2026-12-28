package dev.grasp.client.mixin;

import dev.grasp.client.GraspClient;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardMixin {
    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void grasp$keys(long window, int action, KeyInput input, CallbackInfo ci) {
        // Escape (256) still works, so the player can always reach the pause menu and quit
        if (GraspClient.locked && input.key() != 256
                && MinecraftClient.getInstance().currentScreen == null) ci.cancel();
    }
}
