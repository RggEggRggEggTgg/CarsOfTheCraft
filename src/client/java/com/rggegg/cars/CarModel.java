package com.rggegg.cars;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;

public final class CarModel extends EntityModel<CarEntity> {
    private final ModelPart root;
    private final ModelPart hood;
    private final ModelPart frontBumper;
    private final ModelPart rearBumper;
    private final ModelPart leftDoor;
    private final ModelPart rightDoor;
    private final ModelPart frontLeftWheel;
    private final ModelPart frontRightWheel;
    private final ModelPart rearLeftWheel;
    private final ModelPart rearRightWheel;
    private final ModelPart headlights;

    public CarModel(ModelPart modelRoot) {
        this.root = modelRoot.getChild("car");
        this.hood = this.root.getChild("hood");
        this.frontBumper = this.root.getChild("front_bumper");
        this.rearBumper = this.root.getChild("rear_bumper");
        this.leftDoor = this.root.getChild("left_door");
        this.rightDoor = this.root.getChild("right_door");
        this.frontLeftWheel = this.root.getChild("front_left_wheel");
        this.frontRightWheel = this.root.getChild("front_right_wheel");
        this.rearLeftWheel = this.root.getChild("rear_left_wheel");
        this.rearRightWheel = this.root.getChild("rear_right_wheel");
        this.headlights = this.root.getChild("headlights");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData car = modelData.getRoot().addChild(
                "car",
                ModelPartBuilder.create(),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F)
        );

        car.addChild("underbody",
                ModelPartBuilder.create().uv(0, 0).cuboid(-7.0F, -6.0F, -14.0F, 14.0F, 4.0F, 28.0F),
                ModelTransform.NONE);

        car.addChild("hood",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-6.0F, -8.0F, -14.0F, 12.0F, 2.0F, 8.0F)
                        .uv(96, 64).cuboid(-5.5F, -6.4F, -13.5F, 11.0F, 0.4F, 5.0F),
                ModelTransform.NONE);

        car.addChild("trunk",
                ModelPartBuilder.create().uv(0, 0).cuboid(-6.0F, -8.0F, 6.0F, 12.0F, 2.0F, 7.0F),
                ModelTransform.NONE);

        car.addChild("cabin",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-5.0F, -14.0F, -6.0F, 10.0F, 7.0F, 12.0F)
                        .uv(0, 64).cuboid(-4.65F, -13.0F, -5.6F, 9.3F, 4.5F, 0.35F)
                        .uv(0, 64).cuboid(-4.65F, -13.0F, 5.25F, 9.3F, 4.5F, 0.35F)
                        .uv(0, 64).cuboid(-5.1F, -13.0F, -4.9F, 0.35F, 4.5F, 9.8F)
                        .uv(0, 64).cuboid(4.75F, -13.0F, -4.9F, 0.35F, 4.5F, 9.8F),
                ModelTransform.NONE);

        car.addChild("roof",
                ModelPartBuilder.create().uv(0, 0).cuboid(-4.8F, -15.0F, -4.7F, 9.6F, 1.2F, 9.4F),
                ModelTransform.NONE);

        car.addChild("front_bumper",
                ModelPartBuilder.create()
                        .uv(96, 64).cuboid(-7.3F, -5.3F, -15.0F, 14.6F, 1.8F, 1.2F)
                        .uv(96, 64).cuboid(-6.3F, -4.1F, -15.1F, 12.6F, 0.6F, 0.6F),
                ModelTransform.NONE);

        car.addChild("rear_bumper",
                ModelPartBuilder.create()
                        .uv(96, 64).cuboid(-7.3F, -5.3F, 13.8F, 14.6F, 1.8F, 1.2F),
                ModelTransform.NONE);

        car.addChild("headlights",
                ModelPartBuilder.create()
                        .uv(64, 64).cuboid(-6.2F, -7.1F, -14.2F, 3.2F, 1.6F, 0.5F)
                        .uv(64, 64).cuboid(3.0F, -7.1F, -14.2F, 3.2F, 1.6F, 0.5F),
                ModelTransform.NONE);

        car.addChild("tail_lights",
                ModelPartBuilder.create()
                        .uv(64, 64).cuboid(-6.2F, -7.1F, 13.7F, 3.2F, 1.6F, 0.5F)
                        .uv(64, 64).cuboid(3.0F, -7.1F, 13.7F, 3.2F, 1.6F, 0.5F),
                ModelTransform.NONE);

        ModelPartData leftDoor = car.addChild("left_door",
                ModelPartBuilder.create().uv(0, 0).cuboid(-0.5F, -4.5F, -4.5F, 1.0F, 5.2F, 9.0F),
                ModelTransform.pivot(6.4F, -6.8F, -2.8F));
        leftDoor.addChild("left_door_window",
                ModelPartBuilder.create().uv(0, 64).cuboid(-0.58F, -8.0F, -3.7F, 1.16F, 3.0F, 7.4F),
                ModelTransform.NONE);

        ModelPartData rightDoor = car.addChild("right_door",
                ModelPartBuilder.create().uv(0, 0).cuboid(-0.5F, -4.5F, -4.5F, 1.0F, 5.2F, 9.0F),
                ModelTransform.pivot(-6.4F, -6.8F, -2.8F));
        rightDoor.addChild("right_door_window",
                ModelPartBuilder.create().uv(0, 64).cuboid(-0.58F, -8.0F, -3.7F, 1.16F, 3.0F, 7.4F),
                ModelTransform.NONE);

        car.addChild("front_left_wheel",
                ModelPartBuilder.create().uv(32, 64).cuboid(-2.0F, -3.7F, -4.0F, 4.0F, 7.4F, 8.0F),
                ModelTransform.pivot(7.0F, -2.8F, -9.0F));
        car.addChild("front_right_wheel",
                ModelPartBuilder.create().uv(32, 64).cuboid(-2.0F, -3.7F, -4.0F, 4.0F, 7.4F, 8.0F),
                ModelTransform.pivot(-7.0F, -2.8F, -9.0F));
        car.addChild("rear_left_wheel",
                ModelPartBuilder.create().uv(32, 64).cuboid(-2.0F, -3.7F, -4.0F, 4.0F, 7.4F, 8.0F),
                ModelTransform.pivot(7.0F, -2.8F, 9.0F));
        car.addChild("rear_right_wheel",
                ModelPartBuilder.create().uv(32, 64).cuboid(-2.0F, -3.7F, -4.0F, 4.0F, 7.4F, 8.0F),
                ModelTransform.pivot(-7.0F, -2.8F, 9.0F));

        car.addChild("side_mirrors",
                ModelPartBuilder.create()
                        .uv(96, 64).cuboid(-8.2F, -11.0F, -3.0F, 1.4F, 1.0F, 2.2F)
                        .uv(96, 64).cuboid(6.8F, -11.0F, -3.0F, 1.4F, 1.0F, 2.2F),
                ModelTransform.NONE);

        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(CarEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float wheelSpin = entity.getWheelRotation();
        float steer = entity.getSteeringAngle();

        this.leftDoor.yaw = entity.getDoorAngle();
        this.rightDoor.yaw = -entity.getDoorAngle();
        this.frontLeftWheel.pitch = wheelSpin;
        this.frontRightWheel.pitch = wheelSpin;
        this.rearLeftWheel.pitch = wheelSpin;
        this.rearRightWheel.pitch = wheelSpin;
        this.frontLeftWheel.yaw = steer;
        this.frontRightWheel.yaw = steer;

        float frontDamage = entity.getFrontDamage();
        float rearDamage = entity.getRearDamage();
        this.hood.pitch = -frontDamage * 0.13F;
        this.frontBumper.pivotZ = frontDamage * 1.5F;
        this.rearBumper.pivotZ = rearDamage * 1.1F;
        this.root.roll = entity.getBodyRoll();
        this.leftDoor.pivotX = 6.4F - entity.getLeftDamage() * 0.65F;
        this.rightDoor.pivotX = -6.4F + entity.getRightDamage() * 0.65F;
        this.headlights.visible = entity.hasHeadlights();
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
                       float red, float green, float blue, float alpha) {
        this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
