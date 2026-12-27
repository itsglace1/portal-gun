package com.glace.portalgun.modes;

import com.glace.portalgun.component.ModDataComponents;
import com.glace.portalgun.component.PortalGunData;
import com.glace.portalgun.entity.ModEntities;
import com.glace.portalgun.entity.PortalEntity;
import com.glace.portalgun.world.PortalPlacement;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public class PortalModes {




    public static boolean tryClosePortal(Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(5));
        BlockHitResult hit = player.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double nearestDist = 5;
        if (hit.getType() == HitResult.Type.BLOCK) {
            nearestDist = (hit.getLocation().distanceTo(eye));
        }
        PortalEntity nearest = null;
        for(PortalEntity portal: player.level().getEntitiesOfClass(PortalEntity.class, player.getBoundingBox().inflate(6))) {
            Optional<Vec3> portalHit = portal.getBoundingBox().clip(eye, end);
            if(portalHit.isPresent()) {
                double portalDistance = portalHit.get().distanceTo(eye);
                if(portalDistance < nearestDist) {
                    nearest = portal;
                    nearestDist = portalDistance;
                }
            }
        }
        if(nearest != null) {
            nearest.closeEarly();
            return true;
        }
        return false;
    }

    public static PortalEntity spawnPortal(Level level, PortalPlacement.Placement placement, int lifetime) {
        PortalPlacement.clearPlants(level, PortalPlacement.box(placement.center(), placement.facing(), placement.quarterTurns()));
        PortalEntity portalEntity = new PortalEntity(ModEntities.PORTAL, level);
        portalEntity.setPos(placement.center());
        portalEntity.setFacing(placement.facing());
        portalEntity.setQuarterTurns(placement.quarterTurns());
        portalEntity.setLifetime(lifetime);
        level.addFreshEntity(portalEntity);
        return portalEntity;
    }

    public static void link(PortalEntity a, PortalEntity b) {
        a.link(b);
        b.link(a);
    }

    public static void noRoom(Player player) {
        player.sendOverlayMessage(Component.literal("Not enough room to create a portal!").withColor(TextColor.RED));
        player.level().playSound(null, player.blockPosition() , SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 1.0f, 1.0f);

    }

    public static void openPair(Player player) {
        PortalPlacement.Placement placement = PortalPlacement.find(player.level(), player, 5);
        if(placement == null) {
            noRoom(player);
            return;
        }
        PortalEntity entry = spawnPortal(player.level(), placement, 200);
        double lift;
        if(placement.facing() == Direction.UP) {
            lift = 3;
        } else {
            lift = 0;
        }
        PortalPlacement.Placement exitPlacement = new PortalPlacement.Placement(placement.center().add(10, lift, 0), placement.facing().getOpposite(), placement.quarterTurns());
        PortalEntity exit = spawnPortal(player.level(), exitPlacement, 200);
        link(entry, exit);
    }

}
