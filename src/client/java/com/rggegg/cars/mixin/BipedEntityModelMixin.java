package com.rggegg.cars.mixin;

import com.rggegg.cars.CarEntity;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.model.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public abstract class BipedEntityModelMixin {
    @Shadow public ModelPart rightArm;
    @Shadow public ModelPart leftArm;
    @Shadow public ModelPart rightLeg;
    @Shadow public ModelPart leftLeg;

    @Inject(method = "setAngles", at = @At("TAIL"))
    private void carsOfTheCraft$poseDriver(LivingEntity entity, float limbAngle, float limbDistance,
            float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof AbstractClientPlayerEntity player)
                || !(player.getVehicle() instanceof CarEntity car)) return;

        float steering = car.getSteeringAngle();
        float pedal = car.getPedalInput();

        // Pose the player's real skin-textured arms toward the steering wheel.
        rightArm.pitch = -1.18F;
        leftArm.pitch = -1.18F;
        rightArm.yaw = -0.16F - steering * 0.28F;
        leftArm.yaw = 0.16F - steering * 0.28F;
        rightArm.roll = 0.04F;
        leftArm.roll = -0.04F;

        // Seated legs extend into the footwell; the right foot works the accelerator,
        // while the left foot moves to the brake when reverse/brake input is applied.
        rightLeg.pitch = -1.30F - Math.max(0.0F, pedal) * 0.18F;
        leftLeg.pitch = -1.30F + Math.max(0.0F, -pedal) * 0.18F;
        rightLeg.yaw = 0.10F;
        leftLeg.yaw = -0.10F;
        rightLeg.roll = 0.0F;
        leftLeg.roll = 0.0F;
    }
}
