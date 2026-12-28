package com.rggegg.cars;

import net.minecraft.entity.SpawnReason;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class CarItem extends Item {
    public CarItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }

        BlockPos placePos = context.getBlockPos().offset(context.getSide());
        CarEntity car = CarsOfTheCraft.CAR.create(world, SpawnReason.SPAWN_ITEM);
        if (car == null) {
            return ActionResult.FAIL;
        }

        car.refreshPositionAndAngles(
                placePos.getX() + 0.5D,
                placePos.getY() + 0.05D,
                placePos.getZ() + 0.5D,
                context.getPlayer() == null ? 0.0F : context.getPlayer().getYaw(),
                0.0F
        );

        if (!world.spawnEntity(car)) {
            return ActionResult.FAIL;
        }

        if (context.getPlayer() == null || !context.getPlayer().getAbilities().creativeMode) {
            context.getStack().decrement(1);
        }
        return ActionResult.CONSUME;
    }
}
