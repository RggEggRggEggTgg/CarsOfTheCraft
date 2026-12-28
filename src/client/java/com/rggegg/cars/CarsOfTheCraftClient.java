package com.rggegg.cars;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.network.PacketByteBuf;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.util.Identifier;

public final class CarsOfTheCraftClient implements ClientModInitializer {
    public static final EntityModelLayer CAR_MODEL_LAYER =
            new EntityModelLayer(new Identifier(CarsOfTheCraft.MOD_ID, "sedan"), "main");

    private boolean previousSprint;
    
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(CAR_MODEL_LAYER, CarModel::getTexturedModelData);
        EntityRendererRegistry.register(CarsOfTheCraft.CAR, CarRenderer::new);

        ClientTickEvents.END_CLIENT_TICK.register(this::sendCarControls);
    }

    private void sendCarControls(MinecraftClient client) {
        if (client.player == null || client.options == null) {
            this.previousSprint = false;
            return;
        }

        if (!(client.player.getVehicle() instanceof CarEntity car)) {
            this.previousSprint = false;
            return;
        }

        float throttle = 0.0F;
        if (client.options.forwardKey.isPressed()) throttle += 1.0F;
        if (client.options.backKey.isPressed()) throttle -= 1.0F;

        float steering = 0.0F;
        if (client.options.leftKey.isPressed()) steering += 1.0F;
        if (client.options.rightKey.isPressed()) steering -= 1.0F;

        boolean sprint = client.options.sprintKey.isPressed();
        boolean toggleLights = sprint && !this.previousSprint;
        this.previousSprint = sprint;

        PacketByteBuf packet = PacketByteBufs.create();
        packet.writeVarInt(car.getId());
        packet.writeFloat(throttle);
        packet.writeFloat(steering);
        packet.writeBoolean(client.options.jumpKey.isPressed());
        packet.writeBoolean(toggleLights);
        ClientPlayNetworking.send(CarsOfTheCraft.CONTROL_PACKET, packet);
    }
}
