package dev.grasp.client;

import dev.grasp.LockPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;

public class GraspClient implements ClientModInitializer {
    public static volatile boolean locked;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(LockPayload.ID, (payload, context) -> {
            locked = payload.locked();
            if (locked) {
                KeyBinding.unpressAll();
                context.client().setScreen(null);
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> locked = false);
    }
}
