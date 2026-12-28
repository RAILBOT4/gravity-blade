package dev.grasp.client.mixin;

import dev.grasp.client.GraspClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "updateMouse", at = @At("HEAD"), cancellable = true)
    private void grasp$look(double delta, CallbackInfo ci) {
        if (GraspClient.locked && MinecraftClient.getInstance().currentScreen == null) ci.cancel();
    }

    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void grasp$scroll(long window, double x, double y, CallbackInfo ci) {
        if (GraspClient.locked && MinecraftClient.getInstance().currentScreen == null) ci.cancel();
    }

    @Inject(method = "onMouseButton", at = @At("HEAD"), cancellable = true)
    private void grasp$click(long window, MouseInput input, int action, CallbackInfo ci) {
        if (GraspClient.locked && MinecraftClient.getInstance().currentScreen == null) ci.cancel();
    }
}
