package com.rggegg.cars;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public final class CarsOfTheCraft implements ModInitializer {
    public static final String MOD_ID = "cars_of_the_craft";
    public static final Identifier CONTROL_PACKET = new Identifier(MOD_ID, "car_control");

    public static final net.minecraft.entity.EntityType<CarEntity> CAR = Registry.register(
            Registries.ENTITY_TYPE,
            id("sedan"),
            FabricEntityTypeBuilder.<CarEntity>create(SpawnGroup.MISC, CarEntity::new)
                    .dimensions(EntityDimensions.fixed(2.15F, 1.15F))
                    .trackRangeBlocks(80)
                    .trackedUpdateRate(1)
                    .build()
    );

    public static final Item CAR_ITEM = Registry.register(
            Registries.ITEM,
            id("car_item"),
            new CarItem(new Item.Settings().maxCount(1))
    );

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(CAR_ITEM));

        ServerPlayNetworking.registerGlobalReceiver(CONTROL_PACKET, (server, player, handler, buf, responseSender) -> {
            int entityId = buf.readVarInt();
            float throttle = buf.readFloat();
            float steering = buf.readFloat();
            boolean handbrake = buf.readBoolean();
            boolean toggleLights = buf.readBoolean();

            server.execute(() -> {
                Entity entity = player.getWorld().getEntityById(entityId);
                if (entity instanceof CarEntity car) {
                    car.acceptDriverInput(player, throttle, steering, handbrake, toggleLights);
                }
            });
        });
    }
}
