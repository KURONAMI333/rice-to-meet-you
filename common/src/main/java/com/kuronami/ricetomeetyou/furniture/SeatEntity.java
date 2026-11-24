package com.kuronami.ricetomeetyou.furniture;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
//? if >=1.21.11 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?}

/**
 * 座布団の上にプレイヤーを乗せるための、見えないエンティティ。
 *
 * <p>座布団の上面に置かれ、乗り手が降りた時・座布団が無くなった時・乗り手が居ない時に消える。
 * セーブには残さない（{@code noSave} と {@link #shouldBeSaved()}）。描画はしない。
 */
public final class SeatEntity extends Entity {

    public SeatEntity(EntityType<? extends SeatEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        if (this.getPassengers().isEmpty()
                || !(this.level().getBlockState(this.blockPosition()).getBlock() instanceof SeatBlock)) {
            this.ejectPassengers();
            this.discard();
        }
    }

    //? if >=1.21 {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
    }
    *///?}

    //? if >=1.21.11 {
    /*@Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
    *///?} else {
    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
    //?}

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    //? if >=1.21.11 {
    /*@Override
    public boolean hurtServer(net.minecraft.server.level.ServerLevel level,
            net.minecraft.world.damagesource.DamageSource source, float damage) {
        return false;
    }
    *///?}
}
