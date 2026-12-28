package dev.grasp;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

public final class Holds {
    /** victim -> holder. Concurrent because packet threads read it. */
    private static final Map<UUID, UUID> HELD = new ConcurrentHashMap<>();

    public static boolean isHeld(ServerPlayerEntity p) {
        return HELD.containsKey(p.getUuid());
    }

    public static boolean isHolding(ServerPlayerEntity p) {
        return HELD.containsValue(p.getUuid());
    }

    static void grab(ServerPlayerEntity holder, ServerPlayerEntity victim) {
        HELD.put(victim.getUuid(), holder.getUuid());
        victim.stopRiding();
        victim.stopUsingItem();
        victim.closeHandledScreen();
        ServerPlayNetworking.send(victim, new LockPayload(true));
        sound(victim, SoundEvents.BLOCK_BEACON_ACTIVATE, 1.6f);
    }

    static void release(ServerPlayerEntity holder, boolean hurl) {
        MinecraftServer server = holder.getEntityWorld().getServer();
        for (var entry : new ArrayList<>(HELD.entrySet())) {
            if (!entry.getValue().equals(holder.getUuid())) continue;
            ServerPlayerEntity victim = server.getPlayerManager().getPlayer(entry.getKey());
            HELD.remove(entry.getKey());
            if (victim == null) continue;
            free(victim);
            if (hurl) {
                victim.setVelocity(holder.getRotationVec(1.0f).multiply(2.5).add(0, 0.4, 0));
                victim.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(victim));
                victim.getEntityWorld().spawnParticles(ParticleTypes.SONIC_BOOM,
                        victim.getX(), victim.getY() + 1, victim.getZ(), 1, 0, 0, 0, 0);
                sound(victim, SoundEvents.ENTITY_WARDEN_SONIC_BOOM, 1.0f);
            } else {
                sound(victim, SoundEvents.ENTITY_ENDERMAN_TELEPORT, 0.6f);
            }
        }
    }

    private static void free(ServerPlayerEntity victim) {
        victim.fallDistance = 0;
        victim.currentScreenHandler.syncState();
        ServerPlayNetworking.send(victim, new LockPayload(false));
    }

    static void forget(ServerPlayerEntity leaving) {
        HELD.remove(leaving.getUuid());
        if (isHolding(leaving)) release(leaving, false);
    }

    static void tick(MinecraftServer server) {
        for (var entry : new ArrayList<>(HELD.entrySet())) {
            ServerPlayerEntity victim = server.getPlayerManager().getPlayer(entry.getKey());
            ServerPlayerEntity holder = server.getPlayerManager().getPlayer(entry.getValue());
            boolean valid = victim != null && holder != null && victim.isAlive() && holder.isAlive()
                    && !holder.isSpectator() && holder.getMainHandStack().isOf(Grasp.BLADE)
                    && victim.getEntityWorld() == holder.getEntityWorld();
            if (!valid) {
                HELD.remove(entry.getKey());
                if (victim != null) free(victim);
                continue;
            }
            carry(holder, victim, server.getTicks());
        }
    }

    private static void carry(ServerPlayerEntity holder, ServerPlayerEntity victim, int ticks) {
        Vec3d eye = holder.getEyePos();
        Vec3d wall = holder.raycast(4.5, 1.0f, false).getPos();
        double distance = Math.max(1.0, Math.sqrt(wall.squaredDistanceTo(eye)) - 0.6);
        Vec3d at = eye.add(holder.getRotationVec(1.0f).multiply(distance))
                .add(0, -0.9 + Math.sin(ticks * 0.15) * 0.12, 0);

        victim.setVelocity(0, 0, 0);
        victim.fallDistance = 0;
        victim.stopUsingItem();
        if (victim.currentScreenHandler != victim.playerScreenHandler) victim.closeHandledScreen();
        victim.networkHandler.requestTeleport(at.x, at.y, at.z, holder.getYaw() + 180f, 0f);
        if (ticks % 5 == 0) {
            victim.networkHandler.sendPacket(
                    new UpdateSelectedSlotS2CPacket(victim.getInventory().getSelectedSlot()));
        }

        // two spinning rings around the victim
        ServerWorld world = victim.getEntityWorld();
        for (int i = 0; i < 2; i++) {
            double angle = ticks * 0.3 + i * Math.PI;
            world.spawnParticles(ParticleTypes.WITCH, at.x + Math.cos(angle) * 0.8,
                    at.y + 1 + Math.sin(angle) * 0.6, at.z + Math.sin(angle) * 0.8, 1, 0, 0, 0, 0);
        }
        world.spawnParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y + 0.2, at.z, 3, 0.2, 0.1, 0.2, 0.02);
    }

    private static void sound(ServerPlayerEntity at, SoundEvent event, float pitch) {
        at.getEntityWorld().playSound(null, at.getX(), at.getY(), at.getZ(), event,
                SoundCategory.PLAYERS, 1.0f, pitch);
    }
}
