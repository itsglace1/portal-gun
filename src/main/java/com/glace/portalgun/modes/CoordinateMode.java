package com.glace.portalgun.modes;

import com.glace.portalgun.component.ModDataComponents;
import com.glace.portalgun.component.PortalGunData;
import com.glace.portalgun.entity.PortalEntity;
import com.glace.portalgun.world.PortalPlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class CoordinateMode {

    public static void shoot(Player player) {
        PortalGunData data = player.getMainHandItem().getOrDefault(ModDataComponents.GUN_DATA, PortalGunData.DEFAULT);
        ServerLevel targetLevel = ((ServerLevel) player.level()).getServer().getLevel(data.manualDimension());
        if(targetLevel == null) {
            player.sendOverlayMessage(Component.literal("Unknown Dimension").withColor(TextColor.RED));
            return;
        }
        openTo(player,targetLevel,data.manualPos());
    }

    private static PortalPlacement.Placement findDestination(ServerLevel level, BlockPos target, Direction facing) {
        int x = Mth.clamp(target.getX(), -29999984, 29999984);
        int z = Mth.clamp(target.getZ(), -29999984, 29999984);
        int y = Mth.clamp(target.getY(), level.getMinY() + 1, level.getMaxY() - 4);
        BlockPos start = new BlockPos(x, y, z);
        Direction side = facing.getClockWise();
        BlockPos best = null;
        double bestDistance = 999;
        for(int distX = -16; distX <= 16; distX++) {
            for(int distZ = -16; distZ <= 16; distZ++) {
                for(int distY = -8; distY <= 8; distY++) {
                    double distance = Math.sqrt(distX * distX + distY * distY + distZ * distZ);
                    BlockPos feet = start.offset(distX, distY, distZ);
                    if(distance < bestDistance && fits(level, feet, facing, side)) {
                        best = feet;
                        bestDistance = distance;
                    }
                }
            }
        }
        if(best == null) {
            buildPlatform(level, start, facing, side);
            best = start;
        }
        Vec3 center = Vec3.atBottomCenterOf(best).add(side.getStepX() * 0.5, 1.5, side.getStepZ() * 0.5);
        return new PortalPlacement.Placement(center, facing, 0);
    }

    private static boolean fits(ServerLevel level, BlockPos feet, Direction facing, Direction side) {
        BlockPos under = feet.below();
        BlockPos underRelative = feet.relative(side).below();
        if(!level.getBlockState(under).isFaceSturdy(level, under, Direction.UP) || !level.getBlockState(underRelative).isFaceSturdy(level, underRelative, Direction.UP)) {
            return false;
        }
        Vec3 center = Vec3.atBottomCenterOf(feet).add(side.getStepX() * 0.5, 1.5, side.getStepZ() * 0.5);
        AABB room = PortalPlacement.box(center, facing, 0).expandTowards(facing.getStepX(), 0, facing.getStepZ());
        return level.noCollision(room) && !level.containsAnyLiquid(room);

    }

    private static void buildPlatform(ServerLevel level, BlockPos feet, Direction facing, Direction side) {
        for(int i = -1; i <= 2; i++) {
            for(int j = -1; j <= 1; j++) {
                BlockPos base = feet.relative(side, i).relative(facing, j);
                level.setBlockAndUpdate(base.below(), Blocks.STAINED_GLASS.green().defaultBlockState());
                for(int variableMan = 0; variableMan <= 2; variableMan++) {

                    level.setBlockAndUpdate(base.above(variableMan), Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    public static void openTo(Player player, ServerLevel targetLevel, BlockPos target) {
        PortalPlacement.Placement entryPlacement = PortalPlacement.find(player.level(), player, 5);
        if(entryPlacement == null) {
            PortalModes.noRoom(player);
            return;
        }
        Direction exitFacing;
        if(entryPlacement.facing() == Direction.UP || entryPlacement.facing() == Direction.DOWN) {
            exitFacing = player.getDirection();
        } else {
            exitFacing = entryPlacement.facing().getOpposite();
        }
        PortalPlacement.Placement exitPlacement = findDestination(targetLevel, target, exitFacing);
        PortalEntity entryPortal = PortalModes.spawnPortal(player.level(), entryPlacement, 200);
        PortalEntity exitPortal = PortalModes.spawnPortal(targetLevel, exitPlacement, 200);
        PortalModes.link(entryPortal, exitPortal);
    }
}
