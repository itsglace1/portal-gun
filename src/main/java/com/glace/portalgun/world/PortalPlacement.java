package com.glace.portalgun.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class PortalPlacement {

    public record Placement(Vec3 center, Direction facing, int quarterTurns) {
    }

    public static AABB box(Vec3 center, Direction facing, int quarterTurns) {
        double halfX = 0;
        double halfY = 0;
        double halfZ = 0;

        if (facing == Direction.NORTH || facing == Direction.SOUTH) {
            halfX = 1.0;
            halfY = 1.5;
            halfZ = 0.05;
        } else if (facing == Direction.EAST || facing == Direction.WEST) {
            halfX = 0.05;
            halfY = 1.5;
            halfZ = 1.0;
        } else if (quarterTurns % 2 == 0) {
            halfX = 1.0;
            halfY = 0.05;
            halfZ = 1.5;
        } else {
            halfX = 1.5;
            halfY = 0.05;
            halfZ = 1.0;
        }
        return new AABB(center.subtract(halfX, halfY, halfZ), center.add(halfX, halfY, halfZ));
    }

    public static Placement find(Level level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(5));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 center;
        Direction facing;
        int quarterTurns = 0;
        if (hit.getType() == HitResult.Type.BLOCK) {
            if (hit.getLocation().distanceTo(eye) < 2) {
                return null;
            }
            facing = hit.getDirection();
            center = hit.getLocation().add(facing.getStepX() * 0.06, facing.getStepY() * 0.06, facing.getStepZ() * 0.06);
            if (facing == Direction.UP || facing == Direction.DOWN) {
                quarterTurns = player.getDirection().get2DDataValue();
            }
        } else if (look.y > 0.7) {
            center = end;
            facing = Direction.DOWN;
            quarterTurns = player.getDirection().get2DDataValue();
        } else if (look.y < -0.7) {
            facing = Direction.UP;
            center = end;
            quarterTurns = player.getDirection().get2DDataValue();
        } else {
            center = end.subtract(0, 0.12, 0);
            facing = player.getDirection().getOpposite();
        }
        Direction forward = player.getDirection();
        double maxOffset = 0;
        if (facing == Direction.UP || facing == Direction.DOWN) {
            maxOffset = 1.5;
        }
        for (double offset = 0; offset <= maxOffset; offset += 0.5) {
            Vec3 tryCenter = center.add(forward.getStepX() * offset, 0, forward.getStepZ() * offset);
            if (level.noCollision(box(tryCenter, facing, quarterTurns))) {
                return new Placement(tryCenter, facing, quarterTurns);
            }
        }
        return null;
    }

    public static void clearPlants(Level level, AABB box) {
        AABB box1 = box.inflate(0.5);
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box1.minX, box1.minY, box1.minZ), BlockPos.containing(box1.maxX, box1.maxY, box1.maxZ))) {
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && state.canBeReplaced() && state.getFluidState().isEmpty()) {
                level.destroyBlock(pos, false);
            }
        }
    }
}
