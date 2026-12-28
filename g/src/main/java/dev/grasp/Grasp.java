package dev.grasp;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ToolMaterial;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class Grasp implements ModInitializer {
    public static Item BLADE;

    @Override
    public void onInitialize() {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of("grasp", "gravity_blade"));
        BLADE = Registry.register(Registries.ITEM, key, new GravityBlade(
                new Item.Settings().registryKey(key).sword(ToolMaterial.NETHERITE, 3.0f, -2.4f).fireproof()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(BLADE));

        PayloadTypeRegistry.playS2C().register(LockPayload.ID, LockPayload.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(Holds::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> Holds.forget(handler.player));
    }
}
