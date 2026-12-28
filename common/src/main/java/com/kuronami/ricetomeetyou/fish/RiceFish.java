package com.kuronami.ricetomeetyou.fish;

import net.minecraft.nbt.CompoundTag;
//? if >=1.21.11 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?}
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
//? if >=1.21.11 {
/* import net.minecraft.world.entity.EntitySpawnReason;
*///?} else {
import net.minecraft.world.entity.MobSpawnType;
//?}
//? if >=1.21.11 {
/* import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
*///?} else {
import net.minecraft.world.entity.animal.AbstractSchoolingFish;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
//? if >=1.21 {
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
//?} else {
/*// 1.20.1 はバケツの ItemStack タグへ直接書く。
*///?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
//? if >=1.21.11 {
/*import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;
*///?} else if <1.21 {
/*import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;
*///?} else {
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;
//?}

public class RiceFish extends AbstractSchoolingFish implements GeoEntity {

    private static final EntityDataAccessor<Float> DATA_SIZE =
            SynchedEntityData.defineId(RiceFish.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_TIER =
            SynchedEntityData.defineId(RiceFish.class, EntityDataSerializers.INT);

    private static final String SIZE_KEY = "RiceToMeetYouSize";
    private static final String TIER_KEY = "RiceToMeetYouTier";

    private final FishSpecies species;
    private final RawAnimation swimAnim;
    private final RawAnimation flopAnim;
    private final AnimatableInstanceCache cache;

    public RiceFish(EntityType<? extends RiceFish> type, Level level, FishSpecies species) {
        super(type, level);
        this.species = species;
        this.swimAnim = RawAnimation.begin().thenLoop("animation." + species.id() + ".swim");
        this.flopAnim = RawAnimation.begin().thenLoop("animation." + species.id() + ".flop");
        this.cache = GeckoLibUtil.createInstanceCache(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        //? if >=1.21.11 {
        /*controllers.add(new AnimationController<RiceFish>("controller", 5,
                state -> state.setAndContinue(this.isInWater() ? this.swimAnim : this.flopAnim)));
        *///?} else {
        controllers.add(new AnimationController<>(this, "controller", 5,
                state -> state.setAndContinue(this.isInWater() ? this.swimAnim : this.flopAnim)));
        //?}
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    public FishSpecies species() {
        return this.species;
    }

    //? if >=1.21 {
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SIZE, 1.0f);
        builder.define(DATA_TIER, FishTier.NONE.ordinal());
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SIZE, 1.0f);
        this.entityData.define(DATA_TIER, FishTier.NONE.ordinal());
    }
    *///?}

    public FishSizeData sizeData() {
        return new FishSizeData(this.entityData.get(DATA_SIZE), tier());
    }

    public FishTier tier() {
        int id = this.entityData.get(DATA_TIER);
        FishTier[] tiers = FishTier.values();
        return id >= 0 && id < tiers.length ? tiers[id] : FishTier.NONE;
    }

    public float renderScale() {
        return this.entityData.get(DATA_SIZE);
    }

    public void setSizeData(FishSizeData data) {
        this.entityData.set(DATA_SIZE, data.size());
        this.entityData.set(DATA_TIER, data.tier().ordinal());
    }

    public void rollSize(RandomSource random) {
        setSizeData(this.species.rollSize(random));
    }

    //? if >=1.21.11 {
    /*@Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        FishSizeData data = sizeData();
        output.putFloat(SIZE_KEY, data.size());
        output.putString(TIER_KEY, data.tier().id());
    }

    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.read(SIZE_KEY, com.mojang.serialization.Codec.FLOAT).ifPresent(size ->
                setSizeData(new FishSizeData(size, FishTier.fromId(input.getStringOr(TIER_KEY, "")))));
    }
    *///?} else {
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        FishSizeData data = sizeData();
        tag.putFloat(SIZE_KEY, data.size());
        tag.putString(TIER_KEY, data.tier().id());
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(SIZE_KEY)) {
            setSizeData(new FishSizeData(tag.getFloat(SIZE_KEY),
                    FishTier.fromId(tag.getString(TIER_KEY))));
        }
    }
    //?}

    public void saveToBucketTag(ItemStack bucket) {
        super.saveToBucketTag(bucket);
        FishSizeData data = sizeData();
        //? if >=1.21 {
        CompoundTag tag = bucket.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY).copyTag();
        //?} else {
        /*CompoundTag tag = bucket.getOrCreateTag();
        *///?}
        tag.putFloat(SIZE_KEY, data.size());
        tag.putString(TIER_KEY, data.tier().id());
        //? if >=1.21 {
        CustomData.set(DataComponents.BUCKET_ENTITY_DATA, bucket, tag);
        //?} else {
        /*bucket.getOrCreateTag().merge(tag);
        *///?}
        FishBucket.capture(bucket, data);
    }

    public void loadFromBucketTag(CompoundTag tag) {
        super.loadFromBucketTag(tag);
        //? if >=1.21.11 {
        /*if (tag.getFloat(SIZE_KEY).isPresent()) {
            setSizeData(new FishSizeData(tag.getFloatOr(SIZE_KEY, 0.0F),
                    FishTier.fromId(tag.getStringOr(TIER_KEY, ""))));
        }
        *///?} else {
        if (tag.contains(SIZE_KEY)) {
            setSizeData(new FishSizeData(tag.getFloat(SIZE_KEY),
                    FishTier.fromId(tag.getString(TIER_KEY))));
        }
        //?}
    }

    public ItemStack getBucketItemStack() {
        return this.species.bucketStack();
    }

    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(Items.WATER_BUCKET) || !isAlive()) {
            return super.mobInteract(player, hand);
        }
        ItemStack bucket = getBucketItemStack();
        saveToBucketTag(bucket);
        playSound(getPickupSound(), 1.0f, 1.0f);
        player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, bucket, false));
        discard();
        //? if >=1.21.2 {
        /*return InteractionResult.SUCCESS;
        *///?} else {
        return InteractionResult.sidedSuccess(level().isClientSide());
        //?}
    }

    //? if >=1.21 {
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean causedByPlayer) {
        super.dropCustomDeathLoot(level, source, causedByPlayer);
        //? if >=1.21.11 {
        /*this.spawnAtLocation(level, this.species.fishStack(sizeData()));
        *///?} else {
        this.spawnAtLocation(this.species.fishStack(sizeData()));
        //?}
    }
    //?} else {
    /*protected void dropCustomDeathLoot(DamageSource source, int lootingMultiplier, boolean causedByPlayer) {
        super.dropCustomDeathLoot(source, lootingMultiplier, causedByPlayer);
        this.spawnAtLocation(this.species.fishStack(sizeData()));
    }
    *///?}

    public int getMaxSchoolSize() {
        return this.species.maxSchoolSize();
    }

    public int getMaxSpawnClusterSize() {
        return this.species.maxSchoolSize();
    }

    protected SoundEvent getFlopSound() {
        return switch (this.species) {
            case SHRIMP -> SoundEvents.SALMON_FLOP;
            default -> SoundEvents.COD_FLOP;
        };
    }

    protected SoundEvent getAmbientSound() {
        return switch (this.species) {
            case SHRIMP -> SoundEvents.SALMON_AMBIENT;
            default -> SoundEvents.COD_AMBIENT;
        };
    }

    protected SoundEvent getDeathSound() {
        return switch (this.species) {
            case SHRIMP -> SoundEvents.SALMON_DEATH;
            default -> SoundEvents.COD_DEATH;
        };
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return switch (this.species) {
            case SHRIMP -> SoundEvents.SALMON_HURT;
            default -> SoundEvents.COD_HURT;
        };
    }

    public static boolean canSpawnInWater(EntityType<RiceFish> type, ServerLevelAccessor level,
                                          //? if >=1.21.11 {
                                          /* EntitySpawnReason reason, net.minecraft.core.BlockPos pos, RandomSource random) {
                                          *///?} else {
                                          MobSpawnType reason, net.minecraft.core.BlockPos pos, RandomSource random) {
                                          //?}
        return level.getBlockState(pos).is(Blocks.WATER);
    }
}
