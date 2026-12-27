package com.glace.portalgun.entity;

import com.glace.portalgun.sound.ModSounds;
import com.glace.portalgun.world.PortalPlacement;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class PortalEntity extends Entity {
    private static final EntityDataAccessor<Direction> FACING = SynchedEntityData.defineId(PortalEntity.class, EntityDataSerializers.DIRECTION);
    private static final EntityDataAccessor<Integer> QUARTER_TURNS = SynchedEntityData.defineId(PortalEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LAST_PASS = SynchedEntityData.defineId(PortalEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CLOSE_AT = SynchedEntityData.defineId(PortalEntity.class, EntityDataSerializers.INT);
    private static final int LIFETIME = 200;
    private static final int CLOSE_TICKS = 2;
    private static final int OPEN_TICKS = 2;

    private UUID linkedId;
    private ResourceKey<Level> linkedDimension;
    private Set<UUID> released = new HashSet<>();
    private Map<UUID, Vec3> lastCenter = new HashMap<>();
    private boolean closingSoundPlayed = false;


    public PortalEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    public int getCloseAt() {
        return entityData.get(CLOSE_AT);
    }

    public void setCloseAt(int closeAt) {
        entityData.set(CLOSE_AT, closeAt);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        entityData.define(FACING, Direction.NORTH);
        entityData.define(QUARTER_TURNS, 0);
        entityData.define(LAST_PASS, -100);
        entityData.define(CLOSE_AT, LIFETIME);

    }

    public Direction getFacing() {
        return entityData.get(FACING);
    }

    public int getQuarterTurns() {
        return entityData.get(QUARTER_TURNS);
    }

    public int getLastPass() {
        return entityData.get(LAST_PASS);
    }

    public void setFacing(Direction direction) {
        entityData.set(FACING, direction);
        setBoundingBox(makeBoundingBox(position()));
    }

    public void setQuarterTurns(int quarterTurns) {
        entityData.set(QUARTER_TURNS, quarterTurns);
        setBoundingBox(makeBoundingBox(position()));
    }

    public void markPassed() {
        entityData.set(LAST_PASS, tickCount);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        int quarterTurns = input.getIntOr("quarterTurns", 0);
        Direction direction = Direction.from3DDataValue(input.getIntOr("facing", 0));
        setQuarterTurns(quarterTurns);
        setFacing(direction);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("facing", getFacing().get3DDataValue());
        output.putInt("quarterTurns", getQuarterTurns());

    }

    @Override
    protected AABB makeBoundingBox(Vec3 position) {
        return PortalPlacement.box(position, getFacing(), getQuarterTurns());
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide()) {
            forgetReleasedWhoLeft();
            if(tickCount == 1) {
                level().playSound(null, getX(), getY(), getZ(), ModSounds.PORTAL_OPEN, SoundSource.NEUTRAL, 1f, 1f);
            }
            if(tickCount >= getCloseAt() - CLOSE_TICKS && !closingSoundPlayed) {
                level().playSound(null, getX(), getY(), getZ(), ModSounds.PORTAL_CLOSE, SoundSource.NEUTRAL, 1f, 1f);
                closingSoundPlayed = true;
            }
            if (tickCount >= getCloseAt()) {
                discard();
                return;
            }
            if (tickCount >= OPEN_TICKS && tickCount < getCloseAt() - CLOSE_TICKS) {
                PortalEntity linkedPortal = getLinked();
                if (linkedPortal == null) {
                    return;
                }
                AABB search = stretchedAlongFacing(3);
                Map<UUID, Vec3> newCenters = new HashMap<>();
                Vec3 normal = new Vec3(getFacing().getStepX(), getFacing().getStepY(), getFacing().getStepZ());
                for (Entity entity : level().getEntities(this, search)) {
                    if (entity instanceof PortalEntity || entity.isPassenger() || released.contains(entity.getUUID())) {
                        continue;
                    }
                    Vec3 now = entity.getBoundingBox().getCenter();
                    newCenters.put(entity.getUUID(), now);
                    Vec3 prev = lastCenter.get(entity.getUUID());
                    if (prev != null && crossedThrough(prev, now)) {
                        sendThrough(entity, linkedPortal, prev.subtract(position()).dot(normal) >= 0);

                    } else if (entity.getBoundingBox().intersects(getBoundingBox())) {
                        sendThrough(entity, linkedPortal, now.subtract(position()).dot(normal) >= 0);
                    }
                }
                lastCenter = newCenters;
            }
        }
    }

    private AABB stretchedAlongFacing(double amount) {
        double x = Math.abs(getFacing().getStepX()) * amount;
        double y = Math.abs(getFacing().getStepY()) * amount;
        double z = Math.abs(getFacing().getStepZ()) * amount;
        return getBoundingBox().inflate(x, y, z);
    }

    private void forgetReleasedWhoLeft() {
        AABB zone = stretchedAlongFacing(1.5);
        Set<UUID> inside = new HashSet<>();
        for (Entity entity : level().getEntities(this, zone)) {
            inside.add(entity.getUUID());
        }
        released.retainAll(inside);
    }

    private boolean crossedThrough(Vec3 prev, Vec3 now) {
        Vec3 normal = new Vec3(getFacing().getStepX(), getFacing().getStepY(), getFacing().getStepZ());
        double distPrev = prev.subtract(position()).dot(normal);
        double distNow = now.subtract(position()).dot(normal);
        if (distPrev * distNow < 0) {
            double time = distPrev / (distPrev - distNow);
            Vec3 cross = prev.add(now.subtract(prev).scale(time));
            return getBoundingBox().inflate(0.1).contains(cross);
        }
        return false;
    }

    private void sendThrough(Entity entity, PortalEntity exit, boolean fromFront) {
        Direction out;
        if (fromFront) {
            out = exit.getFacing();
        } else {
            out = exit.getFacing().getOpposite();
        }
        Vec3 spot = exitSpot(entity, exit, out);
        float yaw = entity.getYRot();
        ServerLevel targetLevel = (ServerLevel) exit.level();
        AABB landing = entity.getDimensions(entity.getPose()).makeBoundingBox(spot);
        if(!targetLevel.noCollision(entity, landing)) {
            out = out.getOpposite();
            spot = exitSpot(entity, exit, out);
            landing = entity.getDimensions(entity.getPose()).makeBoundingBox(spot);
            if(!targetLevel.noCollision(entity,landing)) {
                return;
            }
        }
        Entity moved = entity.teleport(new TeleportTransition(targetLevel, spot, entity.getKnownMovement(), yaw, entity.getXRot(), TeleportTransition.DO_NOTHING));
        if (moved != null) {
            exit.release(moved.getUUID());
            markPassed();
            exit.markPassed();
            level().playSound(null, getX(), getY(), getZ(), ModSounds.PORTAL_PASS, SoundSource.NEUTRAL, 1f, 1f);
            exit.level().playSound(null, exit.getX(), exit.getY(), exit.getZ(), ModSounds.PORTAL_PASS, SoundSource.NEUTRAL, 1f, 1f);
        }
    }

    private Vec3 exitSpot(Entity entity, PortalEntity exit, Direction out) {
        Vec3 exitCenter = exit.position();
        double x = exitCenter.x;
        double y;
        double z = exitCenter.z;

        if (out == Direction.UP) {
            y = exitCenter.y + 0.1;
        } else if (out == Direction.DOWN) {
            y = exitCenter.y - entity.getBbHeight() - 0.1;
        } else {
            x += out.getStepX() * 0.6;
            z += out.getStepZ() * 0.6;
            y = exitCenter.y - 1.5 + 0.01;
        }
        return new Vec3(x, y, z);
    }

    @Override
    public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> updatedItems) {
        super.onSyncedDataUpdated(updatedItems);
        setBoundingBox(makeBoundingBox(position()));
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    public void closeEarly() {
        if (tickCount < getCloseAt() - CLOSE_TICKS) {
            setCloseAt(CLOSE_TICKS + tickCount);
            PortalEntity linkedPortal = getLinked();
            if (linkedPortal != null) {
                linkedPortal.closeEarly();
            }
        }
    }

    public PortalEntity getLinked() {
        if (linkedId == null || linkedDimension == null) {
            return null;
        }
        ServerLevel level = ((ServerLevel) level()).getServer().getLevel(linkedDimension);
        if (level == null) {
            return null;
        }
        Entity entity = level.getEntity(linkedId);
        if (entity instanceof PortalEntity) {
            return (PortalEntity) entity;
        } else {
            return null;
        }
    }

    public void link(PortalEntity otherPortal) {
        linkedId = otherPortal.getUUID();
        linkedDimension = otherPortal.level().dimension();
    }

    public void release(UUID uuid) {
        released.add(uuid);
    }

    public void setLifetime(int ticks) {
        setCloseAt(tickCount + ticks);
    }


}

