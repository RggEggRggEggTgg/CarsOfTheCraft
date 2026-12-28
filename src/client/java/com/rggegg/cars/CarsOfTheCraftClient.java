package com.rggegg.cars;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LightBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.network.PacketByteBuf;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import java.util.HashMap;
import java.util.Map;

public final class CarsOfTheCraftClient implements ClientModInitializer {
    public static final EntityModelLayer CAR_MODEL_LAYER = new EntityModelLayer(new Identifier(CarsOfTheCraft.MOD_ID,"vortex_gt"),"main");
    private boolean previousSprint;
    private final Map<BlockPos,BlockState> placedLights=new HashMap<>();

    @Override public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(CAR_MODEL_LAYER,CarModel::getTexturedModelData);
        EntityRendererRegistry.register(CarsOfTheCraft.CAR,CarRenderer::new);
        ClientTickEvents.END_CLIENT_TICK.register(this::sendCarControls);
    }

    private void sendCarControls(MinecraftClient client) {
        if(client.player==null||client.options==null||client.world==null) { previousSprint=false; clearLights(client); return; }
        if(!(client.player.getVehicle() instanceof CarEntity car)) { previousSprint=false; clearLights(client); return; }
        float throttle=0, steering=0;
        if(client.options.forwardKey.isPressed()) throttle+=1;
        if(client.options.backKey.isPressed()) throttle-=1;
        if(client.options.leftKey.isPressed()) steering+=1;
        if(client.options.rightKey.isPressed()) steering-=1;
        boolean sprint=client.options.sprintKey.isPressed();
        boolean toggle=sprint&&!previousSprint; previousSprint=sprint;
        PacketByteBuf packet=PacketByteBufs.create();
        packet.writeVarInt(car.getId()); packet.writeFloat(throttle); packet.writeFloat(steering);
        packet.writeBoolean(client.options.jumpKey.isPressed()); packet.writeBoolean(toggle);
        ClientPlayNetworking.send(CarsOfTheCraft.CONTROL_PACKET,packet);
        updateDynamicHeadlights(client,car);
    }

    // Client-only invisible light blocks create real Minecraft block-light around the car.
    // Existing terrain blocks are never replaced; temporary lights are restored when the car is left.
    private void updateDynamicHeadlights(MinecraftClient client,CarEntity car) {
        if(client.world==null||!car.hasHeadlights()) { clearLights(client); return; }
        if(car.age%2!=0) return;
        clearLights(client);
        Vec3d forward=Vec3d.fromPolar(0.0F,car.getYaw());
        Vec3d start=car.getPos().add(0,0.28,0).add(forward.multiply(0.9));
        for(int i=1;i<=5;i++) {
            Vec3d p=start.add(forward.multiply(i*1.35));
            BlockPos pos=BlockPos.ofFloored(p);
            if(client.world.isAir(pos)&&!placedLights.containsKey(pos)) {
                BlockState old=client.world.getBlockState(pos);
                placedLights.put(pos.toImmutable(),old);
                client.world.setBlockState(pos,Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15,15),Block.NOTIFY_LISTENERS);
            }
        }
    }

    private void clearLights(MinecraftClient client) {
        if(client.world==null) { placedLights.clear(); return; }
        for(Map.Entry<BlockPos,BlockState> entry:placedLights.entrySet()) {
            if(client.world.getBlockState(entry.getKey()).isOf(Blocks.LIGHT))
                client.world.setBlockState(entry.getKey(),entry.getValue(),Block.NOTIFY_LISTENERS);
        }
        placedLights.clear();
    }
}
