package com.kuronami.ricetomeetyou.platform.fabric;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
//?}
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
//? if >=26.1 {
/* *///?} else if >=1.21 {
import net.minecraft.world.ItemInteractionResult;
//?}
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.EntitySpawnReason;
*///?} else {
import net.minecraft.world.entity.MobSpawnType;
//?}
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** NeoForge イベント型の薄い受け皿。イベント処理本体をそのまま Fablic 側から呼ぶために使う。 */
public final class EventAdapters {

    /** Fabric には NeoForgeMod.SWIM_SPEED が無いので、同じ役割の属性を自前で登録する。 */
    public static final net.minecraft.world.entity.ai.attributes.Attribute SWIM_ATTRIBUTE =
            net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE,
                    //? if >=1.21.11 {
                    /*net.minecraft.resources.Identifier.fromNamespaceAndPath("rice_to_meet_you", "swim_speed"),
                    *///?} else if >=1.21 {
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "swim_speed"),
                    //?} else {
                    /*com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", "swim_speed"),
                    *///?}
                    new net.minecraft.world.entity.ai.attributes.RangedAttribute(
                            "attribute.rice_to_meet_you.swim_speed", 1.0D, 0.0D, 1024.0D));

    // レジストリに紐づいた holder を使う。Holder.direct だとキーが無く、プレイヤーの保存（一時停止・終了時）で
    // "Tried to serialize unregistered attribute" によりサーバーが落ちていた
    public static final Holder<net.minecraft.world.entity.ai.attributes.Attribute> SWIM_SPEED =
            net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE.wrapAsHolder(SWIM_ATTRIBUTE);

    private EventAdapters() {
    }

    public enum TriState {
        FALSE, TRUE, DEFAULT
    }

    public static class MobEffectEvent {

        public static class Added {
            private final LivingEntity entity;
            private final MobEffectInstance instance;

            public Added(LivingEntity entity, MobEffectInstance instance) {
                this.entity = entity;
                this.instance = instance;
            }

            public LivingEntity getEntity() {
                return this.entity;
            }

            public MobEffectInstance getEffectInstance() {
                return this.instance;
            }
        }

        public static class Applicable {
            public enum Result {
                DEFAULT, ALLOW, DO_NOT_APPLY
            }
            private final LivingEntity entity;
            private final MobEffectInstance instance;
            private Result result = Result.DEFAULT;

            public Applicable(LivingEntity entity, MobEffectInstance instance) {
                this.entity = entity;
                this.instance = instance;
            }

            public LivingEntity getEntity() {
                return this.entity;
            }

            public MobEffectInstance getEffectInstance() {
                return this.instance;
            }

            public void setResult(Result result) {
                this.result = result;
            }

            public Result result() {
                return this.result;
            }
        }

        public static class Remove {
            private final LivingEntity entity;
            private final MobEffectInstance instance;

            public Remove(LivingEntity entity, MobEffectInstance instance) {
                this.entity = entity;
                this.instance = instance;
            }

            public LivingEntity getEntity() {
                return this.entity;
            }

            public MobEffectInstance getEffectInstance() {
                return this.instance;
            }
        }
    }

    /** 同一の hurt 呼び出しの中だけ使う取り消し印（入れ子の hurt に邪魔されないよう呼び出し側で上書きする）。 */
    private static final ThreadLocal<Boolean> DAMAGE_CANCELED = ThreadLocal.withInitial(() -> false);

    public static void setDamageCanceled(boolean canceled) {
        DAMAGE_CANCELED.set(canceled);
    }

    public static boolean consumeDamageCanceled() {
        boolean value = DAMAGE_CANCELED.get();
        DAMAGE_CANCELED.set(false);
        return value;
    }

    public static class LivingIncomingDamageEvent {
        private final LivingEntity entity;
        private final DamageSource source;
        private float amount;
        private boolean canceled;

        public LivingIncomingDamageEvent(LivingEntity entity, DamageSource source, float amount) {
            this.entity = entity;
            this.source = source;
            this.amount = amount;
        }

        public LivingEntity getEntity() {
            return this.entity;
        }

        public DamageSource getSource() {
            return this.source;
        }

        public float getAmount() {
            return this.amount;
        }

        public void setAmount(float amount) {
            this.amount = amount;
        }

        public boolean isCanceled() {
            return this.canceled;
        }

        public void setCanceled(boolean canceled) {
            this.canceled = canceled;
        }
    }

    public static class LivingDamageEvent {
        public static class Pre {
            private final LivingEntity entity;
            private float newDamage;

            public Pre(LivingEntity entity, float damage) {
                this.entity = entity;
                this.newDamage = damage;
            }

            public LivingEntity getEntity() {
                return this.entity;
            }

            public float getNewDamage() {
                return this.newDamage;
            }

            public void setNewDamage(float damage) {
                this.newDamage = damage;
            }
        }
    }

    public static class PlayerTickEvent {
        public static class Post {
            private final Player entity;

            public Post(Player entity) {
                this.entity = entity;
            }

            public Player getEntity() {
                return this.entity;
            }
        }
    }

    public static class VanillaGameEvent {
        private final net.minecraft.world.entity.Entity cause;
        private boolean canceled;

        public VanillaGameEvent(net.minecraft.world.entity.Entity cause) {
            this.cause = cause;
        }

        public net.minecraft.world.entity.Entity getCause() {
            return this.cause;
        }

        public boolean isCanceled() {
            return this.canceled;
        }

        public void setCanceled(boolean canceled) {
            this.canceled = canceled;
        }
    }

    public static class PlayerEvent {
        public static class PlayerLoggedOutEvent {
            private final Player entity;

            public PlayerLoggedOutEvent(Player entity) {
                this.entity = entity;
            }

            public Player getEntity() {
                return this.entity;
            }
        }

        public static class Clone {
            private final Player original;
            private final Player entity;
            private final boolean wasDeath;

            public Clone(Player original, Player entity, boolean wasDeath) {
                this.original = original;
                this.entity = entity;
                this.wasDeath = wasDeath;
            }

            public Player getOriginal() {
                return this.original;
            }

            public Player getEntity() {
                return this.entity;
            }

            public boolean isWasDeath() {
                return this.wasDeath;
            }
        }

        public static class BreakSpeed {
            private final Player entity;
            private final BlockState state;
            private float newSpeed;

            public BreakSpeed(Player entity, BlockState state, float speed) {
                this.entity = entity;
                this.state = state;
                this.newSpeed = speed;
            }

            public Player getEntity() {
                return this.entity;
            }

            public BlockState getState() {
                return this.state;
            }

            public float getNewSpeed() {
                return this.newSpeed;
            }

            public void setNewSpeed(float speed) {
                this.newSpeed = speed;
            }
        }
    }

    public static class PlayerInteractEvent {
        public static class RightClickItem {
            private final ItemStack stack;

            public RightClickItem(ItemStack stack) {
                this.stack = stack;
            }

            public ItemStack getItemStack() {
                return this.stack;
            }
        }

        public static class RightClickBlock {
            private final Level level;
            private final BlockPos pos;
            private final Player entity;
            private final net.minecraft.world.InteractionHand hand;
            private final ItemStack stack;
            private final BlockHitResult hitVec;
            private TriState useBlock = TriState.DEFAULT;
            private boolean canceled;
            private InteractionResult cancellationResult = InteractionResult.PASS;

            public RightClickBlock(Level level, BlockPos pos, Player entity, ItemStack stack, BlockHitResult hitVec) {
                this(level, pos, entity, net.minecraft.world.InteractionHand.MAIN_HAND, stack, hitVec);
            }

            public RightClickBlock(Level level, BlockPos pos, Player entity, net.minecraft.world.InteractionHand hand,
                                   ItemStack stack, BlockHitResult hitVec) {
                this.level = level;
                this.pos = pos;
                this.entity = entity;
                this.hand = hand;
                this.stack = stack;
                this.hitVec = hitVec;
            }

            public Level getLevel() {
                return this.level;
            }

            public BlockPos getPos() {
                return this.pos;
            }

            public Player getEntity() {
                return this.entity;
            }

            public net.minecraft.world.InteractionHand getHand() {
                return this.hand;
            }

            public ItemStack getItemStack() {
                return this.stack;
            }

            public BlockHitResult getHitVec() {
                return this.hitVec;
            }

            public TriState getUseBlock() {
                return this.useBlock;
            }

            public boolean isCanceled() {
                return this.canceled;
            }

            public void setCanceled(boolean canceled) {
                this.canceled = canceled;
            }

            public InteractionResult getCancellationResult() {
                return this.cancellationResult;
            }

            public void setCancellationResult(InteractionResult result) {
                this.cancellationResult = result;
            }
        }
    }

    public static class LivingEntityUseItemEvent {
        public static class Finish {
            private final LivingEntity entity;
            private final ItemStack item;

            public Finish(LivingEntity entity, ItemStack item) {
                this.entity = entity;
                this.item = item;
            }

            public LivingEntity getEntity() {
                return this.entity;
            }

            public ItemStack getItem() {
                return this.item;
            }
        }
    }

    public static class BlockDropsEvent {
        private final Entity breaker;
        private final List<ItemEntity> drops;
        private final BlockPos pos;
        private final BlockState state;

        public BlockDropsEvent(Entity breaker, List<ItemEntity> drops, BlockPos pos, BlockState state) {
            this.breaker = breaker;
            this.drops = drops;
            this.pos = pos;
            this.state = state;
        }

        public Entity getBreaker() {
            return this.breaker;
        }

        public List<ItemEntity> getDrops() {
            return this.drops;
        }

        public BlockPos getPos() {
            return this.pos;
        }

        public BlockState getState() {
            return this.state;
        }
    }

    public static class LivingDropsEvent {
        private final LivingEntity entity;
        private final DamageSource source;
        private final List<ItemEntity> drops;

        public LivingDropsEvent(LivingEntity entity, DamageSource source, List<ItemEntity> drops) {
            this.entity = entity;
            this.source = source;
            this.drops = drops;
        }

        public LivingEntity getEntity() {
            return this.entity;
        }

        public DamageSource getSource() {
            return this.source;
        }

        public List<ItemEntity> getDrops() {
            return this.drops;
        }
    }

    public static class BabyEntitySpawnEvent {
        private final Player causedByPlayer;
        private final net.minecraft.world.entity.AgeableMob child;

        public BabyEntitySpawnEvent(Player causedByPlayer, net.minecraft.world.entity.AgeableMob child) {
            this.causedByPlayer = causedByPlayer;
            this.child = child;
        }

        public Player getCausedByPlayer() {
            return this.causedByPlayer;
        }

        public net.minecraft.world.entity.AgeableMob getChild() {
            return this.child;
        }
    }

    public static class LivingDeathEvent {
        private final LivingEntity entity;
        private final DamageSource source;

        public LivingDeathEvent(LivingEntity entity, DamageSource source) {
            this.entity = entity;
            this.source = source;
        }

        public LivingEntity getEntity() {
            return this.entity;
        }

        public DamageSource getSource() {
            return this.source;
        }
    }

    public static class PlayerXpEvent {
        public static class PickupXp {
            private final Player entity;
            private final net.minecraft.world.entity.ExperienceOrb orb;

            public PickupXp(Player entity, net.minecraft.world.entity.ExperienceOrb orb) {
                this.entity = entity;
                this.orb = orb;
            }

            public Player getEntity() {
                return this.entity;
            }

            public net.minecraft.world.entity.ExperienceOrb getOrb() {
                return this.orb;
            }
        }
    }

    public static class AttackEntityEvent {
        private final Player entity;
        private final Entity target;

        public AttackEntityEvent(Player entity, Entity target) {
            this.entity = entity;
            this.target = target;
        }

        public Player getEntity() {
            return this.entity;
        }

        public Entity getTarget() {
            return this.target;
        }
    }

    public static class LivingChangeTargetEvent {
        private final LivingEntity entity;
        private final LivingEntity newTarget;
        private boolean canceled;

        public LivingChangeTargetEvent(LivingEntity entity, LivingEntity newTarget) {
            this.entity = entity;
            this.newTarget = newTarget;
        }

        public LivingEntity getEntity() {
            return this.entity;
        }

        public LivingEntity getNewAboutToBeSetTarget() {
            return this.newTarget;
        }

        public boolean isCanceled() {
            return this.canceled;
        }

        public void setCanceled(boolean canceled) {
            this.canceled = canceled;
        }
    }

    public static class MobSpawnEvent {
        public enum Result {
            DEFAULT, FAIL, SUCCESS
        }

        public static class PositionCheck {
            public enum Result {
                DEFAULT, FAIL, SUCCESS
            }

            private final Level level;
            private final double x;
            private final double y;
            private final double z;
            //? if >=1.21.11 {
            /*private final EntitySpawnReason spawnType;
            *///?} else {
            private final MobSpawnType spawnType;
            //?}
            private Result result = Result.DEFAULT;

            //? if >=1.21.11 {
            /*public PositionCheck(Level level, double x, double y, double z, EntitySpawnReason spawnType) {
            *///?} else {
            public PositionCheck(Level level, double x, double y, double z, MobSpawnType spawnType) {
            //?}
                this.level = level;
                this.x = x;
                this.y = y;
                this.z = z;
                this.spawnType = spawnType;
            }

            public Level getLevel() {
                return this.level;
            }

            public double getX() {
                return this.x;
            }

            public double getY() {
                return this.y;
            }

            public double getZ() {
                return this.z;
            }

            //? if >=1.21.11 {
            /*public EntitySpawnReason getSpawnType() {
            *///?} else {
            public MobSpawnType getSpawnType() {
            //?}
                return this.spawnType;
            }

            public void setResult(Result result) {
                this.result = result;
            }

            public Result result() {
                return this.result;
            }
        }
    }

    public static class PlayerSpawnPhantomsEvent {
        public enum Result {
            DEFAULT, ALLOW, DENY
        }

        private final Player entity;
        private Result result = Result.DEFAULT;

        public PlayerSpawnPhantomsEvent(Player entity) {
            this.entity = entity;
        }

        public Player getEntity() {
            return this.entity;
        }

        public void setResult(Result result) {
            this.result = result;
        }

        public Result result() {
            return this.result;
        }
    }

    //? if >=26.1 {
    /* *///?} else {
    public static class WandererTradesEvent {
        private final List<net.minecraft.world.entity.npc.VillagerTrades.ItemListing> genericTrades;

        public WandererTradesEvent(List<net.minecraft.world.entity.npc.VillagerTrades.ItemListing> genericTrades) {
            this.genericTrades = genericTrades;
        }

        public List<net.minecraft.world.entity.npc.VillagerTrades.ItemListing> getGenericTrades() {
            return this.genericTrades;
        }
    }
    //?}

    public static class BuildCreativeModeTabContentsEvent {
        private final ResourceKey<net.minecraft.world.item.CreativeModeTab> tabKey;
        private final Consumer<ItemStack> output;

        public BuildCreativeModeTabContentsEvent(ResourceKey<net.minecraft.world.item.CreativeModeTab> tabKey,
                                                  Consumer<ItemStack> output) {
            this.tabKey = tabKey;
            this.output = output;
        }

        public ResourceKey<net.minecraft.world.item.CreativeModeTab> getTabKey() {
            return this.tabKey;
        }

        public void accept(ItemStack stack) {
            this.output.accept(stack);
        }
    }

    //? if >=1.21 {
    public static class ModifyDefaultComponentsEvent {
        private final net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents.ModifyContext context;

        public ModifyDefaultComponentsEvent(
                net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents.ModifyContext context) {
            this.context = context;
        }

        public void modify(Item item, Consumer<net.minecraft.core.component.DataComponentMap.Builder> consumer) {
            this.context.modify(item, consumer);
        }
    }
    //?}
}
