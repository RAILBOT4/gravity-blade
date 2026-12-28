package dev.grasp;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record LockPayload(boolean locked) implements CustomPayload {
    public static final Id<LockPayload> ID = new Id<>(Identifier.of("grasp", "lock"));
    public static final PacketCodec<RegistryByteBuf, LockPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.BOOLEAN, LockPayload::locked, LockPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
