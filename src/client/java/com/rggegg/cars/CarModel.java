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
    private final ModelPart root, hood, frontBumper, rearBumper, leftDoor, rightDoor;
    private final ModelPart frontLeftWheel, frontRightWheel, rearLeftWheel, rearRightWheel, headlights;
    private final ModelPart steeringWheel, leftArm, rightArm, leftLeg, rightLeg, acceleratorPedal, brakePedal;

    public CarModel(ModelPart modelRoot) {
        root=modelRoot.getChild("car"); hood=root.getChild("hood");
        frontBumper=root.getChild("front_bumper"); rearBumper=root.getChild("rear_bumper");
        leftDoor=root.getChild("left_door"); rightDoor=root.getChild("right_door");
        frontLeftWheel=root.getChild("front_left_wheel"); frontRightWheel=root.getChild("front_right_wheel");
        rearLeftWheel=root.getChild("rear_left_wheel"); rearRightWheel=root.getChild("rear_right_wheel");
        headlights=root.getChild("headlights");
        steeringWheel=root.getChild("steering_wheel"); leftArm=root.getChild("left_arm"); rightArm=root.getChild("right_arm");
        leftLeg=root.getChild("left_leg"); rightLeg=root.getChild("right_leg");
        acceleratorPedal=root.getChild("accelerator_pedal"); brakePedal=root.getChild("brake_pedal");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data=new ModelData();
        ModelPartData car=data.getRoot().addChild("car",ModelPartBuilder.create(),ModelTransform.pivot(0,24,0));
        // Original Vortex GT silhouette: long pointed nose, low canopy, broad rear haunches.
        car.addChild("underbody",ModelPartBuilder.create().uv(0,0).cuboid(-7.4F,-5.4F,-14.8F,14.8F,3.1F,29.6F),ModelTransform.NONE);
        car.addChild("hood",ModelPartBuilder.create()
            .uv(0,0).cuboid(-6.7F,-7.4F,-15.0F,13.4F,2.0F,9.2F)
            .uv(0,40).cuboid(-5.8F,-6.3F,-17.0F,11.6F,1.0F,4.2F)
            .uv(40,40).cuboid(-6.9F,-5.6F,-13.8F,13.8F,0.7F,6.8F),ModelTransform.NONE);
        car.addChild("rear_deck",ModelPartBuilder.create().uv(0,56).cuboid(-6.8F,-7.1F,7.0F,13.6F,1.8F,7.0F),ModelTransform.NONE);
        car.addChild("cabin",ModelPartBuilder.create()
            .uv(0,64).cuboid(-4.9F,-13.2F,-5.6F,9.8F,6.0F,10.8F)
            .uv(40,64).cuboid(-4.45F,-12.6F,-5.0F,8.9F,4.5F,0.35F)
            .uv(40,64).cuboid(-4.45F,-12.6F,5.15F,8.9F,4.5F,0.35F)
            .uv(40,64).cuboid(-5.0F,-12.5F,-4.5F,0.35F,4.4F,9.3F)
            .uv(40,64).cuboid(4.65F,-12.5F,-4.5F,0.35F,4.4F,9.3F),ModelTransform.NONE);
        car.addChild("roof",ModelPartBuilder.create().uv(72,64).cuboid(-4.5F,-14.0F,-3.8F,9.0F,1.0F,7.2F),ModelTransform.NONE);
        car.addChild("front_bumper",ModelPartBuilder.create()
            .uv(0,88).cuboid(-7.6F,-5.2F,-16.0F,15.2F,1.4F,1.4F)
            .uv(36,88).cuboid(-6.7F,-4.4F,-16.2F,13.4F,0.45F,1.0F)
            .uv(0,96).cuboid(-6.2F,-4.0F,-15.0F,12.4F,0.45F,1.2F),ModelTransform.NONE);
        car.addChild("rear_bumper",ModelPartBuilder.create()
            .uv(0,88).cuboid(-7.5F,-5.1F,14.0F,15.0F,1.5F,1.4F)
            .uv(36,88).cuboid(-5.8F,-4.0F,14.2F,11.6F,0.8F,1.0F),ModelTransform.NONE);
        car.addChild("side_skirts",ModelPartBuilder.create()
            .uv(72,88).cuboid(-7.5F,-4.8F,-7.0F,1.0F,1.0F,15.0F)
            .uv(72,88).cuboid(6.5F,-4.8F,-7.0F,1.0F,1.0F,15.0F),ModelTransform.NONE);
        car.addChild("headlights",ModelPartBuilder.create()
            .uv(64,0).cuboid(-6.3F,-6.8F,-15.2F,3.4F,0.7F,0.35F)
            .uv(64,0).cuboid(2.9F,-6.8F,-15.2F,3.4F,0.7F,0.35F)
            .uv(64,8).cuboid(-6.0F,-6.3F,-15.0F,2.8F,0.35F,0.25F)
            .uv(64,8).cuboid(3.2F,-6.3F,-15.0F,2.8F,0.35F,0.25F),ModelTransform.NONE);
        car.addChild("tail_lights",ModelPartBuilder.create().uv(64,16)
            .cuboid(-6.2F,-6.7F,14.0F,12.4F,0.7F,0.35F),ModelTransform.NONE);
        ModelPartData ld=car.addChild("left_door",ModelPartBuilder.create().uv(0,0).cuboid(-0.45F,-4.1F,-4.4F,0.9F,4.7F,8.8F),ModelTransform.pivot(6.7F,-6.2F,-2.7F));
        ld.addChild("left_door_window",ModelPartBuilder.create().uv(40,64).cuboid(-0.5F,-7.3F,-3.7F,1.0F,2.8F,7.4F),ModelTransform.NONE);
        ModelPartData rd=car.addChild("right_door",ModelPartBuilder.create().uv(0,0).cuboid(-0.45F,-4.1F,-4.4F,0.9F,4.7F,8.8F),ModelTransform.pivot(-6.7F,-6.2F,-2.7F));
        rd.addChild("right_door_window",ModelPartBuilder.create().uv(40,64).cuboid(-0.5F,-7.3F,-3.7F,1.0F,2.8F,7.4F),ModelTransform.NONE);
        car.addChild("front_left_wheel",ModelPartBuilder.create().uv(32,104).cuboid(-2.0F,-3.8F,-4.0F,4.0F,7.6F,8.0F),ModelTransform.pivot(7.1F,-2.6F,-9.5F));
        car.addChild("front_right_wheel",ModelPartBuilder.create().uv(32,104).cuboid(-2.0F,-3.8F,-4.0F,4.0F,7.6F,8.0F),ModelTransform.pivot(-7.1F,-2.6F,-9.5F));
        car.addChild("rear_left_wheel",ModelPartBuilder.create().uv(32,104).cuboid(-2.0F,-3.8F,-4.0F,4.0F,7.6F,8.0F),ModelTransform.pivot(7.1F,-2.6F,9.2F));
        car.addChild("rear_right_wheel",ModelPartBuilder.create().uv(32,104).cuboid(-2.0F,-3.8F,-4.0F,4.0F,7.6F,8.0F),ModelTransform.pivot(-7.1F,-2.6F,9.2F));
        // Animated cockpit driver rig and foot controls.
        ModelPartData sw=car.addChild("steering_wheel",ModelPartBuilder.create()
            .uv(0,112).cuboid(-2.7F,-0.35F,-0.35F,5.4F,0.7F,0.7F)
            .cuboid(-0.35F,-2.7F,-0.35F,0.7F,5.4F,0.7F)
            .cuboid(-0.35F,-0.35F,-0.55F,0.7F,0.7F,1.1F),ModelTransform.pivot(-2.4F,-9.1F,-5.2F));
        sw.addChild("wheel_column",ModelPartBuilder.create().uv(16,112).cuboid(-0.45F,-0.45F,0.0F,0.9F,0.9F,2.5F),ModelTransform.NONE);
        car.addChild("left_arm",ModelPartBuilder.create().uv(24,112).cuboid(-0.42F,-0.42F,-3.7F,0.84F,0.84F,4.1F).cuboid(-0.48F,-0.48F,-0.45F,0.96F,0.96F,0.9F),ModelTransform.pivot(-4.0F,-8.0F,-2.5F));
        car.addChild("right_arm",ModelPartBuilder.create().uv(24,112).cuboid(-0.42F,-0.42F,-3.7F,0.84F,0.84F,4.1F).cuboid(-0.48F,-0.48F,-0.45F,0.96F,0.96F,0.9F),ModelTransform.pivot(-0.8F,-8.0F,-2.5F));
        car.addChild("left_leg",ModelPartBuilder.create().uv(40,112).cuboid(-0.55F,-0.55F,-2.8F,1.1F,1.1F,3.2F).cuboid(-0.48F,-0.48F,-0.45F,0.96F,0.96F,1.0F),ModelTransform.pivot(-3.6F,-5.6F,1.7F));
        car.addChild("right_leg",ModelPartBuilder.create().uv(40,112).cuboid(-0.55F,-0.55F,-2.8F,1.1F,1.1F,3.2F).cuboid(-0.48F,-0.48F,-0.45F,0.96F,0.96F,1.0F),ModelTransform.pivot(-1.4F,-5.6F,1.7F));
        car.addChild("accelerator_pedal",ModelPartBuilder.create().uv(56,112).cuboid(-0.55F,-0.12F,-0.8F,1.1F,0.25F,1.6F),ModelTransform.pivot(-1.2F,-5.5F,-4.4F));
        car.addChild("brake_pedal",ModelPartBuilder.create().uv(56,112).cuboid(-0.55F,-0.12F,-0.8F,1.1F,0.25F,1.6F),ModelTransform.pivot(-3.1F,-5.5F,-4.4F));
        car.addChild("rear_wing",ModelPartBuilder.create().uv(88,88).cuboid(-7.2F,-9.0F,11.0F,14.4F,0.6F,2.0F)
            .cuboid(-5.8F,-8.8F,10.8F,0.7F,2.0F,0.7F).cuboid(5.1F,-8.8F,10.8F,0.7F,2.0F,0.7F),ModelTransform.NONE);
        return TexturedModelData.of(data,128,128);
    }

    @Override public void setAngles(CarEntity e,float limbAngle,float limbDistance,float progress,float headYaw,float headPitch) {
        float spin=e.getWheelRotation(), steer=e.getSteeringAngle();
        float pedal=e.getPedalInput();
        leftDoor.yaw=e.getDoorAngle(); rightDoor.yaw=-e.getDoorAngle();
        frontLeftWheel.pitch=spin; frontRightWheel.pitch=spin; rearLeftWheel.pitch=spin; rearRightWheel.pitch=spin;
        frontLeftWheel.yaw=steer; frontRightWheel.yaw=steer;
        frontLeftWheel.pivotY=-2.6F+e.getSuspensionFL()*16.0F;
        frontRightWheel.pivotY=-2.6F+e.getSuspensionFR()*16.0F;
        rearLeftWheel.pivotY=-2.6F+e.getSuspensionRL()*16.0F;
        rearRightWheel.pivotY=-2.6F+e.getSuspensionRR()*16.0F;
        float front=e.getFrontDamage(), rear=e.getRearDamage();
        hood.pitch=-front*0.13F; frontBumper.pivotZ=front*1.5F; rearBumper.pivotZ=rear*1.1F;
        root.roll=e.getBodyRoll();
        leftDoor.pivotX=6.7F-e.getLeftDamage()*0.65F; rightDoor.pivotX=-6.7F+e.getRightDamage()*0.65F;
        headlights.visible=e.hasHeadlights();
        steeringWheel.roll=-steer*1.35F;
        leftArm.yaw=-steer*0.28F; rightArm.yaw=-steer*0.28F;
        leftArm.pitch=steer*0.12F; rightArm.pitch=steer*0.12F;
        acceleratorPedal.pitch=pedal>0.0F?pedal*0.38F:0.0F;
        brakePedal.pitch=pedal<0.0F?-pedal*0.42F:0.0F;
        rightLeg.pitch=pedal>0.0F?-pedal*0.18F:0.0F;
        leftLeg.pitch=pedal<0.0F?pedal*0.18F:0.0F;
    }
    @Override public void render(MatrixStack matrices,VertexConsumer vertices,int light,int overlay,float r,float g,float b,float a) {
        root.render(matrices,vertices,light,overlay,r,g,b,a);
    }
}
