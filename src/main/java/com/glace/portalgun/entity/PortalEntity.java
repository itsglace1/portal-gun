package com.glace.portalgun.entity;

import com.glace.portalgun.world.PortalPlacement;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class PortalEntity extends Entity {
    private static final EntityDataAccessor<Direction> FACING = SynchedEntityData.defineId(PortalEntity.class, EntityDataSerializers.DIRECTION);
    private static final EntityDataAccessor<Integer> QUARTER_TURNS = SynchedEntityData.defineId(PortalEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LAST_PASS = SynchedEntityData.defineId(PortalEntity.class, EntityDataSerializers.INT);

    public PortalEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        entityData.define(FACING, Direction.NORTH);
        entityData.define(QUARTER_TURNS, 0);
        entityData.define(LAST_PASS, -100);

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
        if(!level().isClientSide()) {
            if(tickCount == 100) {
                markPassed();
            }
            if(tickCount >= 200) {
                discard();
            }
        }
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
}
