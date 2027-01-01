package com.kuronami.ricetomeetyou.gather;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.annotation.Nullable;

import com.kuronami.ricetomeetyou.fish.RiceFish;
import com.kuronami.ricetomeetyou.register.ModEntities;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModSounds;
import com.kuronami.ricetomeetyou.sound.SoundKit;
import com.kuronami.ricetomeetyou.vfx.HarpoonRopeMath;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
//? if >=1.21.11 {
/*import net.minecraft.core.PositionAndRotation;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
*///?} else {
import net.minecraft.world.entity.projectile.AbstractArrow;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 投げられた銛。水中では水の抵抗をほぼ受けずに直進し、水棲の相手へ圧倒的な火力を出す。
 * 水中で命中するか一定時間飛ぶと、ロープで手元へ戻ってくる。陸上では低い初速と強い重力で短く落ち、
 * 命中した相手を引き寄せず、地面に刺さって拾える（自動では戻らない）。
 */
public class ThrownHarpoonEntity extends AbstractArrow {

    /** 陸で刺さった銛を拾えるまま残す時間（tick、60秒）。過ぎたら落として消す。 */
    private static final int STUCK_TICKS = 1200;
    /** オフハンドから投げたことを示す返却スロット番号。 */
    public static final int OFFHAND_SLOT = 40;
    private static final EntityDataAccessor<Boolean> DATA_HAS_HOOKED_LOOT =
            SynchedEntityData.defineId(ThrownHarpoonEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_STUCK_IN_GROUND =
            SynchedEntityData.defineId(ThrownHarpoonEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_OWNER_ID =
            SynchedEntityData.defineId(ThrownHarpoonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_RETURNING =
            SynchedEntityData.defineId(ThrownHarpoonEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_THROWN_UNDERWATER =
            SynchedEntityData.defineId(ThrownHarpoonEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_OFFHAND =
            SynchedEntityData.defineId(ThrownHarpoonEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_RETURN_SLOT =
            SynchedEntityData.defineId(ThrownHarpoonEntity.class, EntityDataSerializers.INT);

    /** 水棲とみなすバニラのエンティティ id。パッケージ名が版で変わるクラスを直接参照しない。 */
    private static final Set<String> AQUATIC_IDS = Set.of(
            "squid", "glow_squid", "drowned", "guardian", "elder_guardian", "turtle", "axolotl", "dolphin",
            "cod", "salmon", "tropical_fish", "pufferfish", "tadpole");

    private ItemStack harpoonStack = new ItemStack(ModItems.HARPOON.get());
    private final List<UUID> reeledDropIds = new ArrayList<>();
    private int returnSlot = -1;
    private int flightTicks;
    private int stuckTicks;
    private float ropeTension;
    private float ropeTensionO;
    private boolean dealtDamage;

    public ThrownHarpoonEntity(EntityType<? extends ThrownHarpoonEntity> type, Level level) {
        super(type, level);
    }

    public ThrownHarpoonEntity(Level level, LivingEntity shooter, ItemStack stack) {
        //? if >=1.21 {
        super(ModEntities.THROWN_HARPOON.get(), shooter, level, stack.copy(), null);
        //?} else {
        /*super(ModEntities.THROWN_HARPOON.get(), shooter, level);
        *///?}
        this.harpoonStack = stack.copy();
        if (!level.isClientSide()) {
            this.entityData.set(DATA_OWNER_ID, shooter != null ? shooter.getId() : -1);
        }
    }

    //? if >=1.21 {
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_HAS_HOOKED_LOOT, false);
        builder.define(DATA_STUCK_IN_GROUND, false);
        builder.define(DATA_OWNER_ID, -1);
        builder.define(DATA_RETURNING, false);
        builder.define(DATA_THROWN_UNDERWATER, false);
        builder.define(DATA_OFFHAND, false);
        builder.define(DATA_RETURN_SLOT, -1);
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_HAS_HOOKED_LOOT, false);
        this.entityData.define(DATA_STUCK_IN_GROUND, false);
        this.entityData.define(DATA_OWNER_ID, -1);
        this.entityData.define(DATA_RETURNING, false);
        this.entityData.define(DATA_THROWN_UNDERWATER, false);
        this.entityData.define(DATA_OFFHAND, false);
        this.entityData.define(DATA_RETURN_SLOT, -1);
    }
    *///?}

    @Override
    public void setOwner(@Nullable Entity owner) {
        super.setOwner(owner);
        if (!this.level().isClientSide()) {
            this.entityData.set(DATA_OWNER_ID, owner != null ? owner.getId() : -1);
        }
    }

    /** クライアントでも持ち主を参照できるよう、SynchedEntityData の ID フォールバック込みで解決する。 */
    public Entity resolveOwner() {
        Entity owner = this.getOwner();
        if (owner != null) {
            return owner;
        }
        int id = this.entityData.get(DATA_OWNER_ID);
        return id >= 0 ? this.level().getEntity(id) : null;
    }

    /** 水中で獲物やドロップへ命中し、ロープを張って引き寄せているか（クライアント同期）。 */
    public boolean hasHookedLoot() {
        return this.entityData.get(DATA_HAS_HOOKED_LOOT);
    }

    private void setHookedLoot(boolean hooked) {
        if (this.entityData.get(DATA_HAS_HOOKED_LOOT) != hooked) {
            this.entityData.set(DATA_HAS_HOOKED_LOOT, hooked);
        }
    }

    public boolean isStuckSynced() {
        return this.entityData.get(DATA_STUCK_IN_GROUND);
    }

    private void setStuckSynced(boolean stuck) {
        if (this.entityData.get(DATA_STUCK_IN_GROUND) != stuck) {
            this.entityData.set(DATA_STUCK_IN_GROUND, stuck);
        }
    }

    /** 持ち主から伸びる縄を描くか。陸で刺さって残留中や、別アイテム/別スロットへ持ち替え中は描かない。 */
    public boolean shouldShowRope() {
        Entity owner = this.resolveOwner();
        if (owner == null || this.isStuckSynced()) {
            return false;
        }
        if (owner instanceof Player player) {
            boolean offhand = this.isOffhandThrow();
            ItemStack held = offhand ? player.getOffhandItem() : player.getMainHandItem();
            //? if >=1.21.11 {
            /*int selectedSlot = player.getInventory().getSelectedSlot();
            *///?} else {
            int selectedSlot = player.getInventory().selected;
            //?}
            return HarpoonRopeMath.shouldShowRopeForHand(
                    offhand,
                    held.is(ModItems.HARPOON.get()),
                    held.isEmpty(),
                    this.entityData.get(DATA_RETURN_SLOT),
                    selectedSlot);
        }
        return true;
    }

    public boolean isReturning() {
        return this.entityData.get(DATA_RETURNING);
    }

    public void setReturning(boolean returning) {
        if (this.entityData.get(DATA_RETURNING) != returning) {
            this.entityData.set(DATA_RETURNING, returning);
        }
        this.setNoPhysics(returning);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_RETURNING.equals(key)) {
            this.setNoPhysics(this.isReturning());
        }
    }

    public void setThrownUnderwater(boolean thrownUnderwater) {
        if (this.entityData.get(DATA_THROWN_UNDERWATER) != thrownUnderwater) {
            this.entityData.set(DATA_THROWN_UNDERWATER, thrownUnderwater);
        }
    }

    public boolean wasThrownUnderwater() {
        return this.entityData.get(DATA_THROWN_UNDERWATER);
    }

    public void setReturnSlot(int slot) {
        this.returnSlot = slot;
        boolean offhand = slot == OFFHAND_SLOT;
        if (this.entityData.get(DATA_OFFHAND) != offhand) {
            this.entityData.set(DATA_OFFHAND, offhand);
        }
        if (this.entityData.get(DATA_RETURN_SLOT) != slot) {
            this.entityData.set(DATA_RETURN_SLOT, slot);
        }
    }

    public int returnSlot() {
        return this.returnSlot;
    }

    /** オフハンドから投げられたか（ロープの手元側の左右に使う、クライアント同期）。 */
    public boolean isOffhandThrow() {
        return this.entityData.get(DATA_OFFHAND);
    }

    /** 補間付きのロープ張力（0=たるみ、1=張り）。 */
    public float getRopeTension(float partialTicks) {
        return Mth.lerp(partialTicks, this.ropeTensionO, this.ropeTension);
    }

    private boolean shouldSuppressServerSnap(double x, double y, double z) {
        if (this.isReturning() && this.resolveOwner() != null) {
            return true;
        }
        if (!this.isStuckInGround() && !this.isStuckSynced()
                && this.position().distanceToSqr(x, y, z) < 3.5D * 3.5D) {
            return true;
        }
        return false;
    }

    //? if >=1.21.11 {
    /*@Override
    protected InterpolationHandler createInterpolationHandler() {
        return new InterpolationHandler() {
            @Override
            public PositionAndRotation target() {
                return null;
            }

            @Override
            public boolean interpolateTo(PositionPath position, float yRot, float xRot, boolean hasRotation) {
                if (position == null) {
                    return false;
                }
                // 帰還中・飛行中（3.5ブロック未満）はクライアント自走を優先し、1tick遅延パケットの逆引きスナップを抑止する。
                Vec3 dest = position.endPosition();
                return ThrownHarpoonEntity.this.shouldSuppressServerSnap(dest.x, dest.y, dest.z);
            }

            @Override
            public void interpolate() {
            }

            @Override
            public void applyPredictedMovement(Vec3 delta) {
            }

            @Override
            public boolean hasActiveInterpolation() {
                return false;
            }

            @Override
            public void cancel() {
            }
        };
    }
    *///?} else if >=1.21 {
    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        if (this.shouldSuppressServerSnap(x, y, z)) {
            return;
        }
        super.lerpTo(x, y, z, yRot, xRot, steps);
    }
    //?} else {
    /*@Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
        if (this.shouldSuppressServerSnap(x, y, z)) {
            return;
        }
        super.lerpTo(x, y, z, yRot, xRot, steps, teleport);
    }
    *///?}

    /** 水中抵抗ほぼゼロ。水中をレーザーのように直進させる。 */
    @Override
    public float getWaterInertia() {
        return 0.99F;
    }

    @Override
    public void tick() {
        this.ropeTensionO = this.ropeTension;
        this.ropeTension = HarpoonRopeMath.nextTension(this.ropeTension,
                this.isReturning() || this.hasHookedLoot(), 0.05F);
        if (this.isReturning()) {
            this.returnTick();
            return;
        }

        super.tick();
        if (!this.level().isClientSide()) {
            if (this.entityData.get(DATA_OWNER_ID) < 0) {
                Entity owner = this.getOwner();
                if (owner != null) {
                    this.entityData.set(DATA_OWNER_ID, owner.getId());
                }
            }
            this.setStuckSynced(this.isStuckInGround());
        }

        // 陸上投擲はバニラの矢より強い重力で短く落とす（水中の直進は保つ）。
        if (!this.wasThrownUnderwater() && !this.isInWater() && !this.isNoGravity() && !this.isStuckInGround()) {
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, motion.y - GatherRules.HARPOON_LAND_EXTRA_GRAVITY, motion.z);
        }

        if (this.level().isClientSide()) {
            if (this.isInWater()) {
                this.trailParticles();
            }
            return;
        }

        this.flightTicks++;
        boolean water = this.wasThrownUnderwater() || this.isInWater();
        if (!this.isStuckInGround() && this.flightTicks > GatherRules.HARPOON_MAX_FLIGHT_TICKS
                && GatherRules.harpoonAutoReturns(water)) {
            this.setReturning(true);
        }
    }

    private boolean isStuckInGround() {
        //? if >=1.21.11 {
        /*return this.isInGround();
        *///?} else {
        return this.inGround;
        //?}
    }

    @Override
    protected void tickDespawn() {
        this.stuckTicks++;
        if (this.stuckTicks < STUCK_TICKS) {
            return;
        }
        if (this.level().isClientSide()) {
            return;
        }
        // 陸で刺さったまま消える時は、ロープで戻らない代わりに必ず現物を落とす。
        if (this.pickup != AbstractArrow.Pickup.CREATIVE_ONLY) {
            this.dropHarpoon();
        }
        this.discard();
    }

    private void trailParticles() {
        this.level().addParticle(ParticleTypes.BUBBLE, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
        this.level().addParticle(ParticleTypes.BUBBLE, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
        this.level().addParticle(ParticleTypes.SPLASH, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
    }

    private void returnTick() {
        this.setOldPosAndRot();
        this.setNoPhysics(true);
        this.setNoGravity(true);
        if (this.level().isClientSide() && this.hasHookedLoot() && this.isInWater()) {
            this.trailParticles();
        }

        Entity ownerEntity = this.resolveOwner();
        Player owner = ownerEntity instanceof Player player ? player : null;
        if (owner == null || !owner.isAlive() || owner.level() != this.level()) {
            if (!this.level().isClientSide()) {
                this.releaseReeledDrops();
                if (this.pickup != AbstractArrow.Pickup.CREATIVE_ONLY) {
                    this.dropHarpoon();
                }
                this.discard();
            }
            return;
        }

        Vec3 target = owner.getEyePosition().subtract(0.0, 0.3, 0.0);
        Vec3 delta = target.subtract(this.position());
        double distance = delta.length();
        if (distance < 1.8) {
            if (!this.level().isClientSide()) {
                if (this.pickup != AbstractArrow.Pickup.CREATIVE_ONLY) {
                    this.giveBack(owner);
                }
                this.deliverReeledDrops(owner);
                this.playSound(SoundEvents.ITEM_PICKUP, 0.5F, 1.3F);
                this.discard();
            }
            return;
        }

        Vec3 direction = delta.scale(1.0 / distance);
        this.setDeltaMovement(direction.scale(1.65));
        this.setPos(this.getX() + direction.x * 1.65, this.getY() + direction.y * 1.65,
                this.getZ() + direction.z * 1.65);
        if (!this.level().isClientSide()) {
            this.pullReeledDrops();
        }
        float targetYaw = (float) (Mth.atan2(-direction.x, -direction.z) * 180.0F / (float) Math.PI);
        float targetPitch = (float) (Mth.atan2(-direction.y, direction.horizontalDistance()) * 180.0F / (float) Math.PI);
        this.setYRot(Mth.rotLerp(0.35F, this.getYRot(), targetYaw));
        this.setXRot(Mth.rotLerp(0.35F, this.getXRot(), targetPitch));
    }

    private void pullReeledDrops() {
        if (this.reeledDropIds.isEmpty() || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        this.reeledDropIds.removeIf(id -> {
            Entity entity = serverLevel.getEntity(id);
            if (!(entity instanceof ItemEntity item) || !item.isAlive()) {
                return true;
            }
            item.setNoPickUpDelay();
            item.setNoGravity(true);
            item.setDeltaMovement(Vec3.ZERO);
            item.setPos(this.getX(), this.getY(), this.getZ());
            //? if <1.21.11 {
            item.hasImpulse = true;
            //?}
            return false;
        });
    }

    private void deliverReeledDrops(Player owner) {
        if (this.reeledDropIds.isEmpty() || !(this.level() instanceof ServerLevel serverLevel)) {
            this.reeledDropIds.clear();
            return;
        }
        for (UUID id : this.reeledDropIds) {
            Entity entity = serverLevel.getEntity(id);
            if (!(entity instanceof ItemEntity item) || !item.isAlive()) {
                continue;
            }
            item.setNoGravity(false);
            item.setNoPickUpDelay();
            item.setDeltaMovement(Vec3.ZERO);
            item.setPos(owner.getX(), owner.getY() + 0.5, owner.getZ());
            //? if <1.21.11 {
            item.hasImpulse = true;
            //?}
            item.playerTouch(owner);
        }
        this.reeledDropIds.clear();
    }

    private void releaseReeledDrops() {
        if (this.reeledDropIds.isEmpty() || !(this.level() instanceof ServerLevel serverLevel)) {
            this.reeledDropIds.clear();
            return;
        }
        for (UUID id : this.reeledDropIds) {
            Entity entity = serverLevel.getEntity(id);
            if (entity instanceof ItemEntity item && item.isAlive()) {
                item.setNoGravity(false);
                item.setDeltaMovement(Vec3.ZERO);
                //? if <1.21.11 {
                item.hasImpulse = true;
                //?}
            }
        }
        this.reeledDropIds.clear();
    }

    @Override
    public void playerTouch(Player player) {
        Entity owner = this.getOwner();
        if (owner != null && !player.getUUID().equals(owner.getUUID())) {
            return;
        }
        super.playerTouch(player);
        // 帰還中にバニラの接触回収が returnTick の距離判定より先に走っても、引き寄せたドロップを確実に渡す。
        if (this.isRemoved() && !this.level().isClientSide()) {
            this.deliverReeledDrops(player);
        }
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (!this.level().isClientSide()) {
            this.setHookedLoot(false);
            this.setStuckSynced(false);
            if (!this.reeledDropIds.isEmpty()) {
                this.releaseReeledDrops();
            }
        }
        super.remove(reason);
    }

    @Override
    protected boolean tryPickup(Player player) {
        if (this.pickup == AbstractArrow.Pickup.CREATIVE_ONLY) {
            return player.getAbilities().instabuild;
        }
        if (this.pickup == AbstractArrow.Pickup.ALLOWED) {
            ItemStack stack = this.returnStack().copy();
            if (stack.isEmpty()) {
                return true;
            }
            return this.placeInPreferredSlot(player, stack);
        }
        return false;
    }

    private boolean placeInPreferredSlot(Player owner, ItemStack stack) {
        if (this.returnSlot == OFFHAND_SLOT && owner.getOffhandItem().isEmpty()) {
            owner.setItemInHand(InteractionHand.OFF_HAND, stack);
            return true;
        }
        if (this.returnSlot >= 0 && this.returnSlot < 9
                && owner.getInventory().getItem(this.returnSlot).isEmpty()) {
            owner.getInventory().setItem(this.returnSlot, stack);
            return true;
        }
        if (owner.getMainHandItem().isEmpty()) {
            owner.setItemInHand(InteractionHand.MAIN_HAND, stack);
            return true;
        }
        return owner.getInventory().add(stack);
    }

    private void giveBack(Player owner) {
        ItemStack stack = this.returnStack().copy();
        if (stack.isEmpty()) {
            return;
        }
        if (!this.placeInPreferredSlot(owner, stack)) {
            //? if >=1.21.11 {
            /*if (owner.level() instanceof ServerLevel serverLevel) {
                owner.spawnAtLocation(serverLevel, stack);
            }
            *///?} else {
            owner.drop(stack, false);
            //?}
        }
    }

    private void dropHarpoon() {
        ItemStack stack = this.returnStack();
        if (stack.isEmpty()) {
            return;
        }
        //? if >=1.21.11 {
        /*if (this.level() instanceof ServerLevel serverLevel) {
            this.spawnAtLocation(serverLevel, stack);
        }
        *///?} else {
        this.spawnAtLocation(stack);
        //?}
    }

    private ItemStack returnStack() {
        //? if >=1.21 {
        return this.getPickupItem();
        //?} else {
        /*return this.harpoonStack;
        *///?}
    }

    @Override
    public void onHitEntity(EntityHitResult hit) {
        if (this.dealtDamage || this.isReturning()) {
            return;
        }
        if (!(hit.getEntity() instanceof LivingEntity target)) {
            return;
        }
        this.dealtDamage = true;

        boolean inWater = this.isInWater() || target.isInWater() || this.wasThrownUnderwater();
        float damage = damageFor(target, inWater);

        if (!this.level().isClientSide()) {
            Entity ownerEntity = this.getOwner();
            Set<UUID> existingDrops = new HashSet<>();
            for (ItemEntity item : this.level().getEntitiesOfClass(ItemEntity.class,
                    target.getBoundingBox().inflate(3.5))) {
                existingDrops.add(item.getUUID());
            }
            DamageSource source = this.damageSources().arrow(this, ownerEntity != null ? ownerEntity : this);
            //? if >=1.21.11 {
            /*if (this.level() instanceof ServerLevel serverLevel) {
                target.hurtServer(serverLevel, source, damage);
            }
            *///?} else {
            target.hurt(source, damage);
            //?}

            this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.0F);
            if (inWater) {
                this.setHookedLoot(true);
                this.playSound(SoundEvents.PLAYER_SPLASH, 0.7F, 1.15F);
                this.hitParticles(ParticleTypes.SPLASH, 10);
                this.hitParticles(ParticleTypes.BUBBLE, 8);
            }

            if (GatherRules.harpoonPulls(inWater) && ownerEntity != null) {
                SoundKit.play(this.level(), this.blockPosition(), ModSounds.HARPOON_ROPE_REEL.get(),
                        SoundSource.PLAYERS, 0.85F, 1.0F, SoundKit.SPREAD_MECHANISM);
                Vec3 pull = ownerEntity.position().subtract(target.position()).normalize();
                if (target.isAlive()) {
                    target.setDeltaMovement(pull.scale(0.85).add(0.0, 0.15, 0.0));
                    //? if <1.21.11 {
                    target.hurtMarked = true;
                    //?}
                } else {
                    // 倒した直後のドロップを吹っ飛ばすと pickupDelay の間にプレイヤー後方へ飛び越えて見失う。
                    // ロープで戻る銛と一緒に手元まで引き寄せ、到達時にそのまま渡す。
                    for (ItemEntity item : this.level().getEntitiesOfClass(ItemEntity.class,
                            target.getBoundingBox().inflate(3.5))) {
                        if (!existingDrops.contains(item.getUUID())) {
                            this.reeledDropIds.add(item.getUUID());
                            item.setNoPickUpDelay();
                            item.setNoGravity(true);
                            item.setDeltaMovement(Vec3.ZERO);
                            //? if <1.21.11 {
                            item.hasImpulse = true;
                            //?}
                        }
                    }
                }
            }
        }

        if (GatherRules.harpoonAutoReturns(inWater)) {
            this.setReturning(true);
        } else if (!this.level().isClientSide()) {
            // 陸の命中では戻らず、その場に落ちて拾える。
            if (this.pickup != AbstractArrow.Pickup.CREATIVE_ONLY) {
                this.dropHarpoon();
            }
            this.discard();
        }
    }

    private void hitParticles(net.minecraft.core.particles.SimpleParticleType type, int count) {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(type, this.getX(), this.getY(), this.getZ(),
                    count, 0.35, 0.35, 0.35, 0.12);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        if (this.isReturning()) {
            return;
        }
        if (this.wasThrownUnderwater() || this.isInWater()) {
            this.playSound(SoundEvents.TRIDENT_HIT_GROUND, 0.8F, 1.1F);
            this.setDeltaMovement(Vec3.ZERO);
            this.setReturning(true);
            return;
        }
        // 陸では地面に刺さる（inGround）。拾うか、時間が過ぎれば現物を落とす。
        this.setNoGravity(false);
        super.onHitBlock(hit);
    }

    /** 水中文脈かと水棲かから、当たった時の威力を選ぶ（単位テスト用に純粋な形でも公開）。 */
    public static float damageValue(boolean inWaterContext, boolean aquatic) {
        return GatherRules.harpoonDamage(inWaterContext, aquatic);
    }

    public static float damageFor(LivingEntity target, boolean inWaterContext) {
        return damageValue(inWaterContext, isAquatic(target));
    }

    public static boolean isAquatic(LivingEntity target) {
        if (target instanceof RiceFish) {
            return true;
        }
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).getPath();
        return AQUATIC_IDS.contains(id);
    }

    //? if >=1.21 {
    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.HARPOON.get());
    }
    //?} else {
    /*@Override
    protected ItemStack getPickupItem() {
        return this.harpoonStack;
    }
    *///?}

    //? if >=1.21.11 {
    /*@Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("FlightTicks", this.flightTicks);
        output.putInt("ReturnSlot", this.returnSlot);
        output.putBoolean("ThrownUnderwater", this.wasThrownUnderwater());
        output.putBoolean("DealtDamage", this.dealtDamage);
        output.putBoolean("Returning", this.isReturning());
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        super.readAdditionalSaveData(input);
        this.flightTicks = input.getIntOr("FlightTicks", 0);
        this.setReturnSlot(input.getIntOr("ReturnSlot", -1));
        this.setThrownUnderwater(input.getBooleanOr("ThrownUnderwater", false));
        this.dealtDamage = input.getBooleanOr("DealtDamage", false);
        this.setReturning(input.getBooleanOr("Returning", false));
        this.harpoonStack = this.getPickupItem();
    }
    *///?} else if >=1.21 {
    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("FlightTicks", this.flightTicks);
        compound.putInt("ReturnSlot", this.returnSlot);
        compound.putBoolean("ThrownUnderwater", this.wasThrownUnderwater());
        compound.putBoolean("DealtDamage", this.dealtDamage);
        compound.putBoolean("Returning", this.isReturning());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.flightTicks = compound.getInt("FlightTicks");
        this.setReturnSlot(compound.contains("ReturnSlot") ? compound.getInt("ReturnSlot") : -1);
        this.setThrownUnderwater(compound.getBoolean("ThrownUnderwater"));
        this.dealtDamage = compound.getBoolean("DealtDamage");
        this.setReturning(compound.getBoolean("Returning"));
        this.harpoonStack = this.getPickupItem();
    }
    //?} else {
    /*@Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("FlightTicks", this.flightTicks);
        compound.putInt("ReturnSlot", this.returnSlot);
        compound.putBoolean("ThrownUnderwater", this.wasThrownUnderwater());
        compound.putBoolean("DealtDamage", this.dealtDamage);
        compound.putBoolean("Returning", this.isReturning());
        compound.put("Harpoon", this.harpoonStack.save(new CompoundTag()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.flightTicks = compound.getInt("FlightTicks");
        this.setReturnSlot(compound.contains("ReturnSlot") ? compound.getInt("ReturnSlot") : -1);
        this.setThrownUnderwater(compound.getBoolean("ThrownUnderwater"));
        this.dealtDamage = compound.getBoolean("DealtDamage");
        this.setReturning(compound.getBoolean("Returning"));
        if (compound.contains("Harpoon")) {
            this.harpoonStack = ItemStack.of(compound.getCompound("Harpoon"));
        }
    }
    *///?}
}
