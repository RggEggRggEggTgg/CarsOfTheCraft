package com.rggegg.cars;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;

public final class CarEntity extends Entity {
    private static final TrackedData<Float> DOOR_ANGLE = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> WHEEL_ROTATION = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> STEERING_ANGLE = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> PEDAL_INPUT = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> BODY_ROLL = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> SUSP_FL = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> SUSP_FR = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> SUSP_RL = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> SUSP_RR = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> ENGINE_HEALTH = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> TYRE_HEALTH = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> FRONT_DAMAGE = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> REAR_DAMAGE = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> LEFT_DAMAGE = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> RIGHT_DAMAGE = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Boolean> HEADLIGHTS = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private float throttleInput;
    private float steeringInput;
    private boolean handbrakeInput;
    private boolean wasOccupied;
    private boolean wasColliding;
    private int doorHoldTicks;
    private int collisionCooldown;

    public CarEntity(EntityType<? extends CarEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(DOOR_ANGLE, 0.0F);
        this.dataTracker.startTracking(WHEEL_ROTATION, 0.0F);
        this.dataTracker.startTracking(STEERING_ANGLE, 0.0F);
        this.dataTracker.startTracking(PEDAL_INPUT, 0.0F);
        this.dataTracker.startTracking(BODY_ROLL, 0.0F);
        this.dataTracker.startTracking(SUSP_FL, 0.0F);
        this.dataTracker.startTracking(SUSP_FR, 0.0F);
        this.dataTracker.startTracking(SUSP_RL, 0.0F);
        this.dataTracker.startTracking(SUSP_RR, 0.0F);
        this.dataTracker.startTracking(ENGINE_HEALTH, 1.0F);
        this.dataTracker.startTracking(TYRE_HEALTH, 1.0F);
        this.dataTracker.startTracking(FRONT_DAMAGE, 0.0F);
        this.dataTracker.startTracking(REAR_DAMAGE, 0.0F);
        this.dataTracker.startTracking(LEFT_DAMAGE, 0.0F);
        this.dataTracker.startTracking(RIGHT_DAMAGE, 0.0F);
        this.dataTracker.startTracking(HEADLIGHTS, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            this.tickServerPhysics();
            this.tickDoors();
            if (this.collisionCooldown > 0) {
                this.collisionCooldown--;
            }
        } else {
            this.tickClientEffects();
        }
    }

    private void tickServerPhysics() {
        boolean occupied = !this.getPassengerList().isEmpty();
        if (occupied && !this.wasOccupied) {
            this.doorHoldTicks = 12;
        } else if (!occupied && this.wasOccupied) {
            this.doorHoldTicks = 34;
        }
        this.wasOccupied = occupied;

        if (!occupied) {
            this.throttleInput = 0.0F;
            this.steeringInput = 0.0F;
            this.handbrakeInput = false;
        }

        Vec3d velocity = this.getVelocity();
        float yawRadians = this.getYaw() * ((float) Math.PI / 180.0F);
        Vec3d forward = new Vec3d(-MathHelper.sin(yawRadians), 0.0D, MathHelper.cos(yawRadians));
        double forwardSpeed = velocity.x * forward.x + velocity.z * forward.z;
        Vec3d lateralVelocity = new Vec3d(velocity.x, 0.0D, velocity.z).subtract(forward.multiply(forwardSpeed));

        float engine = this.dataTracker.get(ENGINE_HEALTH);
        float tyreGrip = this.dataTracker.get(TYRE_HEALTH);
        double maxForwardSpeed = 1.20D * (0.55D + 0.45D * engine);
        double acceleration = 0.034D * (0.45D + 0.55D * engine);

        if (this.throttleInput > 0.0F) {
            forwardSpeed += this.throttleInput * acceleration;
        } else if (this.throttleInput < 0.0F) {
            if (forwardSpeed > 0.07D) {
                forwardSpeed = Math.max(0.0D, forwardSpeed - 0.060D);
            } else {
                forwardSpeed -= 0.020D * -this.throttleInput;
            }
        }

        forwardSpeed = MathHelper.clamp(forwardSpeed, -0.48D, maxForwardSpeed);
        double speedRatio = Math.min(1.0D, Math.abs(forwardSpeed) / 0.8D);
        double grip = this.handbrakeInput ? 0.91D : 0.70D + (tyreGrip * 0.16D);
        lateralVelocity = lateralVelocity.multiply(grip);

        float turnRate = (float) (0.20D + speedRatio * 2.65D);
        if (this.handbrakeInput) {
            turnRate *= 1.18F;
        }
        if (Math.abs(forwardSpeed) > 0.015D) {
            this.setYaw(this.getYaw() + this.steeringInput * turnRate * (forwardSpeed >= 0.0D ? 1.0F : -1.0F));
        }

        yawRadians = this.getYaw() * ((float) Math.PI / 180.0F);
        forward = new Vec3d(-MathHelper.sin(yawRadians), 0.0D, MathHelper.cos(yawRadians));
        Vec3d horizontal = forward.multiply(forwardSpeed).add(lateralVelocity);

        double drag = this.handbrakeInput ? 0.955D : (occupied && this.throttleInput != 0.0F ? 0.992D : 0.982D);
        horizontal = horizontal.multiply(drag);
        double vertical = this.isOnGround() ? Math.max(0.0D, velocity.y) : velocity.y - 0.08D;
        this.setVelocity(horizontal.x, vertical, horizontal.z);

        float wheelRotation = this.dataTracker.get(WHEEL_ROTATION);
        this.dataTracker.set(WHEEL_ROTATION, wheelRotation + (float) (forwardSpeed * 0.22D));
        this.dataTracker.set(STEERING_ANGLE, this.steeringInput * 0.42F);
        this.dataTracker.set(PEDAL_INPUT, occupied ? this.throttleInput : 0.0F);
        this.dataTracker.set(BODY_ROLL, MathHelper.lerp(0.22F, this.dataTracker.get(BODY_ROLL), -this.steeringInput * (float) speedRatio * 0.12F));
        this.tickSuspension();

        double impactSpeed = horizontal.horizontalLength();
        this.move(MovementType.SELF, this.getVelocity());
        if (this.horizontalCollision && !this.wasColliding && this.collisionCooldown == 0 && impactSpeed > 0.15D) {
            float impact = (float) MathHelper.clamp((impactSpeed - 0.12D) * 0.72D, 0.04D, 0.65D);
            this.applyImpactDamage(impact, Math.abs(this.steeringInput) > 0.5F);
            this.setVelocity(this.getVelocity().multiply(0.28D, 0.0D, 0.28D));
            this.collisionCooldown = 10;
            this.getWorld().playSound(null, this.getBlockPos(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.NEUTRAL, 0.35F, 1.35F);
        }
        this.wasColliding = this.horizontalCollision;

        if (this.isOnGround() && this.getVelocity().y != 0.0D) {
            this.setVelocity(this.getVelocity().x, 0.0D, this.getVelocity().z);
        }
    }

    private void tickSuspension() {
        // Four independent short-travel spring units. Raycasts sample the ground beneath each wheel.
        float fl = sampleWheelTravel(-0.43D, -0.56D);
        float fr = sampleWheelTravel(0.43D, -0.56D);
        float rl = sampleWheelTravel(-0.43D, 0.56D);
        float rr = sampleWheelTravel(0.43D, 0.56D);
        this.dataTracker.set(SUSP_FL, MathHelper.lerp(0.38F, this.dataTracker.get(SUSP_FL), fl));
        this.dataTracker.set(SUSP_FR, MathHelper.lerp(0.38F, this.dataTracker.get(SUSP_FR), fr));
        this.dataTracker.set(SUSP_RL, MathHelper.lerp(0.38F, this.dataTracker.get(SUSP_RL), rl));
        this.dataTracker.set(SUSP_RR, MathHelper.lerp(0.38F, this.dataTracker.get(SUSP_RR), rr));
    }

    private float sampleWheelTravel(double localX, double localZ) {
        float yaw = this.getYaw() * ((float)Math.PI / 180.0F);
        double wx = this.getX() + localX * MathHelper.cos(yaw) - localZ * MathHelper.sin(yaw);
        double wz = this.getZ() + localX * MathHelper.sin(yaw) + localZ * MathHelper.cos(yaw);
        Vec3d start = new Vec3d(wx, this.getY() + 0.55D, wz);
        Vec3d end = new Vec3d(wx, this.getY() - 0.22D, wz);
        BlockHitResult hit = this.getWorld().raycast(new RaycastContext(start, end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this));
        if (hit.getType() == net.minecraft.util.hit.HitResult.Type.MISS) return 0.0F;
        return MathHelper.clamp((float)(hit.getPos().y - this.getY() + 0.05D), -0.14F, 0.14F);
    }

    private void tickDoors() {
        if (this.doorHoldTicks > 0) {
            this.doorHoldTicks--;
        }
        float target = this.doorHoldTicks > 0 ? 1.15F : 0.0F;
        float current = this.dataTracker.get(DOOR_ANGLE);
        this.dataTracker.set(DOOR_ANGLE, MathHelper.lerp(0.16F, current, target));
    }

    private void tickClientEffects() {
        if (this.dataTracker.get(HEADLIGHTS) && this.age % 2 == 0) {
            Vec3d forward = this.getForwardVector();
            double startX = this.getX() + forward.x * 0.82D;
            double startY = this.getY() + 0.60D;
            double startZ = this.getZ() + forward.z * 0.82D;
            for (int i = 1; i <= 5; i++) {
                double distance = i * 0.72D;
                this.getWorld().addParticle(
                        ParticleTypes.END_ROD,
                        startX + forward.x * distance,
                        startY - i * 0.035D,
                        startZ + forward.z * distance,
                        forward.x * 0.015D,
                        0.0D,
                        forward.z * 0.015D
                );
            }
        }

        if (this.dataTracker.get(ENGINE_HEALTH) < 0.42F && this.age % 5 == 0) {
            Vec3d forward = this.getForwardVector();
            this.getWorld().addParticle(ParticleTypes.SMOKE,
                    this.getX() - forward.x * 0.8D,
                    this.getY() + 0.45D,
                    this.getZ() - forward.z * 0.8D,
                    0.0D, 0.012D, 0.0D);
        }
    }

    private Vec3d getForwardVector() {
        float yawRadians = this.getYaw() * ((float) Math.PI / 180.0F);
        return new Vec3d(-MathHelper.sin(yawRadians), 0.0D, MathHelper.cos(yawRadians));
    }

    public void acceptDriverInput(PlayerEntity player, float throttle, float steering, boolean handbrake, boolean toggleLights) {
        if (player != this.getFirstPassenger()) {
            return;
        }
        this.throttleInput = MathHelper.clamp(throttle, -1.0F, 1.0F);
        this.steeringInput = MathHelper.clamp(steering, -1.0F, 1.0F);
        this.handbrakeInput = handbrake;
        if (toggleLights) {
            this.dataTracker.set(HEADLIGHTS, !this.dataTracker.get(HEADLIGHTS));
            this.getWorld().playSound(null, this.getBlockPos(), SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.NEUTRAL, 0.45F, this.dataTracker.get(HEADLIGHTS) ? 1.4F : 0.8F);
        }
    }

    private void applyImpactDamage(float amount, boolean sideImpact) {
        if (sideImpact) {
            if (this.steeringInput > 0.0F) {
                this.dataTracker.set(LEFT_DAMAGE, MathHelper.clamp(this.dataTracker.get(LEFT_DAMAGE) + amount, 0.0F, 1.0F));
            } else {
                this.dataTracker.set(RIGHT_DAMAGE, MathHelper.clamp(this.dataTracker.get(RIGHT_DAMAGE) + amount, 0.0F, 1.0F));
            }
        } else if (this.throttleInput >= 0.0F) {
            this.dataTracker.set(FRONT_DAMAGE, MathHelper.clamp(this.dataTracker.get(FRONT_DAMAGE) + amount, 0.0F, 1.0F));
        } else {
            this.dataTracker.set(REAR_DAMAGE, MathHelper.clamp(this.dataTracker.get(REAR_DAMAGE) + amount, 0.0F, 1.0F));
        }

        this.dataTracker.set(ENGINE_HEALTH, Math.max(0.0F, this.dataTracker.get(ENGINE_HEALTH) - amount * 0.30F));
        this.dataTracker.set(TYRE_HEALTH, Math.max(0.0F, this.dataTracker.get(TYRE_HEALTH) - amount * 0.13F));
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld().isClient || this.isRemoved()) {
            return true;
        }
        this.applyImpactDamage(MathHelper.clamp(amount * 0.035F, 0.03F, 0.5F), false);
        return true;
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player.getVehicle() == this) {
            return ActionResult.SUCCESS;
        }
        if (!this.getPassengerList().isEmpty()) {
            return ActionResult.PASS;
        }
        if (!this.getWorld().isClient) {
            // Force the mount request through so mobile interaction reliably boards the car.
            boolean mounted = player.startRiding(this, true);
            if (mounted) {
                this.doorHoldTicks = 12;
            }
        }
        return ActionResult.success(this.getWorld().isClient);
    }

    @Override
    public float getTargetingMargin() {
        // Slightly forgiving hitbox for tapping the car on touch screens.
        return 0.55F;
    }

    public float getDoorAngle() {
        return this.dataTracker.get(DOOR_ANGLE);
    }

    public float getWheelRotation() {
        return this.dataTracker.get(WHEEL_ROTATION);
    }

    public float getSteeringAngle() {
        return this.dataTracker.get(STEERING_ANGLE);
    }

    public float getPedalInput() { return this.dataTracker.get(PEDAL_INPUT); }

    public float getBodyRoll() {
        return this.dataTracker.get(BODY_ROLL);
    }

    public float getSuspensionFL() { return this.dataTracker.get(SUSP_FL); }
    public float getSuspensionFR() { return this.dataTracker.get(SUSP_FR); }
    public float getSuspensionRL() { return this.dataTracker.get(SUSP_RL); }
    public float getSuspensionRR() { return this.dataTracker.get(SUSP_RR); }

    public float getEngineHealth() {
        return this.dataTracker.get(ENGINE_HEALTH);
    }

    public float getTyreHealth() {
        return this.dataTracker.get(TYRE_HEALTH);
    }

    public float getFrontDamage() {
        return this.dataTracker.get(FRONT_DAMAGE);
    }

    public float getRearDamage() {
        return this.dataTracker.get(REAR_DAMAGE);
    }

    public float getLeftDamage() {
        return this.dataTracker.get(LEFT_DAMAGE);
    }

    public float getRightDamage() {
        return this.dataTracker.get(RIGHT_DAMAGE);
    }

    public boolean hasHeadlights() {
        return this.dataTracker.get(HEADLIGHTS);
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putFloat("EngineHealth", this.dataTracker.get(ENGINE_HEALTH));
        nbt.putFloat("TyreHealth", this.dataTracker.get(TYRE_HEALTH));
        nbt.putFloat("FrontDamage", this.dataTracker.get(FRONT_DAMAGE));
        nbt.putFloat("RearDamage", this.dataTracker.get(REAR_DAMAGE));
        nbt.putFloat("LeftDamage", this.dataTracker.get(LEFT_DAMAGE));
        nbt.putFloat("RightDamage", this.dataTracker.get(RIGHT_DAMAGE));
        nbt.putBoolean("Headlights", this.dataTracker.get(HEADLIGHTS));
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.dataTracker.set(ENGINE_HEALTH, nbt.contains("EngineHealth") ? nbt.getFloat("EngineHealth") : 1.0F);
        this.dataTracker.set(TYRE_HEALTH, nbt.contains("TyreHealth") ? nbt.getFloat("TyreHealth") : 1.0F);
        this.dataTracker.set(FRONT_DAMAGE, nbt.getFloat("FrontDamage"));
        this.dataTracker.set(REAR_DAMAGE, nbt.getFloat("RearDamage"));
        this.dataTracker.set(LEFT_DAMAGE, nbt.getFloat("LeftDamage"));
        this.dataTracker.set(RIGHT_DAMAGE, nbt.getFloat("RightDamage"));
        this.dataTracker.set(HEADLIGHTS, nbt.getBoolean("Headlights"));
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengerList().isEmpty() && passenger instanceof PlayerEntity;
    }

    @Override
    public double getMountedHeightOffset() {
        return 0.48D;
    }

    @Override
    public boolean collidesWith(Entity other) {
        return other != this.getFirstPassenger() && super.collidesWith(other);
    }
}
