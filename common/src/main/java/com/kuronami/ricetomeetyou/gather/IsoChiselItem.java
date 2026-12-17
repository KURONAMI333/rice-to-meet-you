package com.kuronami.ricetomeetyou.gather;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;

//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
//?} else {
/*// 1.20.1 は DiggerItem の Tier が属性を持つ。
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if >=1.21.11 {
/*import net.minecraft.world.item.ToolMaterial;
*///?} else {
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
//?}
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 磯ノミ（DESIGN 4.2.2「貝・ウニと素潜り」）。貝・ウニのブロックの適正ツールで、ほぼ一撃。
 * ツルハシ・素手でも獲れるが遅い。耐久は鉄のツルハシ程度（250）。
 * 付くエンチャントは効率強化と耐久力だけ（アイテムタグ enchantable/mining・durability で決まる）。
 *
 * <p>水中では最速で、貝・海藻は一撃で刈れ、増えて落ちる。水中の岩は右クリックでこじ開けて
 * 磯の恵みがまれに出る（同じ岩は60秒に1回）。
 */
//? if >=1.21.11 {
/*public final class IsoChiselItem extends Item {
*///?} else {
public final class IsoChiselItem extends DiggerItem {
//?}

    /** 貝・海藻を刈る速さ。 */
    public static final float RICH_SPEED = 18.0F;
    /** サンゴ・プリズマリン・岩・砂を削る速さ。 */
    public static final float ROCKY_SPEED = 10.0F;
    /** 同じ岩をこじ開けられるまでの間隔（tick、60秒）。 */
    public static final int ROCK_COOLDOWN_TICKS = 1200;
    /** こじ開けのクールダウンを覚えておく上限。超えたら古いものから忘れる。 */
    private static final int ROCK_COOLDOWN_LIMIT = 2048;
    /** 増えて落ちる確率。 */
    private static final float BONUS_DROP_CHANCE = 0.35F;

    private static final Map<RockKey, Long> ROCK_COOLDOWNS = new HashMap<>();

    private record RockKey(ResourceKey<Level> dimension, BlockPos pos) {
    }

    //? if >=1.21.11 {
    /*private static final ToolMaterial MATERIAL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 12.0F, 1.0F, 14,
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                    net.minecraft.resources.Identifier.fromNamespaceAndPath(
                            com.kuronami.ricetomeetyou.RiceToMeetYou.MODID, "repairs_iso_chisel")));
    *///?} else {
    private static final Tier TIER = new Tier() {
        public int getUses() {
            return 250;
        }

        public float getSpeed() {
            return 12.0F;
        }

        public float getAttackDamageBonus() {
            return 1.0F;
        }

        public TagKey<Block> getIncorrectBlocksForDrops() {
            return net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "incorrect_for_iron_tool"));
        }

        public int getLevel() {
            return 2;
        }

        public int getEnchantmentValue() {
            return 14;
        }

        public Ingredient getRepairIngredient() {
            return Ingredient.of(Items.IRON_INGOT);
        }
    };
    //?}

    public IsoChiselItem(Item.Properties properties) {
        //? if >=1.21.11 {
        /*super(MATERIAL.applyToolProperties(properties, ShellfishTags.SHELLFISH, 1.0F, -2.8F, 0.0F));
        *///?} else if >=1.21 {
        super(TIER, ShellfishTags.SHELLFISH,
                properties.component(DataComponents.ATTRIBUTE_MODIFIERS, createAttributes(TIER, 1.0F, -2.8F)));
        //?} else {
        /*// 1.20.1 の DiggerItem は属性引数を取る。
        super(1.0F, 12.0F, TIER, ShellfishTags.SHELLFISH, properties);
        *///?}
    }

    /** 貝・海藻。水中で一撃、増えて落ちる。 */
    private static boolean isRich(BlockState state) {
        return state.is(ShellfishTags.SHELLFISH)
                || state.is(ModBlocks.WAKAME.get()) || state.is(ModBlocks.TENGUSA.get())
                || state.is(ModBlocks.AMANORI.get())
                || state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT)
                || state.is(Blocks.SEAGRASS) || state.is(Blocks.TALL_SEAGRASS)
                || state.is(Blocks.SEA_PICKLE);
    }

    /** 増えて落ちる対象。貝と、自前・バニラの海藻。 */
    private static boolean isBonusHarvest(BlockState state) {
        return state.is(ShellfishTags.SHELLFISH)
                || state.is(ModBlocks.WAKAME.get()) || state.is(ModBlocks.TENGUSA.get())
                || state.is(ModBlocks.AMANORI.get())
                || state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT);
    }

    /** サンゴ・プリズマリン・岩・砂。水中で速く削れる。 */
    private static boolean isRocky(BlockState state) {
        return state.is(BlockTags.CORALS) || state.is(BlockTags.CORAL_BLOCKS)
                || state.is(BlockTags.WALL_CORALS)
                || state.is(Blocks.PRISMARINE) || state.is(Blocks.PRISMARINE_BRICKS)
                || state.is(Blocks.DARK_PRISMARINE)
                || state.is(Blocks.SAND) || state.is(Blocks.GRAVEL)
                || state.is(Blocks.COBBLESTONE) || state.is(Blocks.STONE);
    }

    private static boolean isCrackable(BlockState state) {
        return state.is(Blocks.STONE) || state.is(Blocks.COBBLESTONE) || state.is(Blocks.ANDESITE)
                || state.is(Blocks.DIORITE) || state.is(Blocks.GRANITE) || state.is(Blocks.GRAVEL)
                || state.is(Blocks.SAND) || state.is(Blocks.PRISMARINE)
                || state.is(Blocks.PRISMARINE_BRICKS) || state.is(Blocks.DARK_PRISMARINE);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (isRich(state)) {
            return RICH_SPEED;
        }
        if (isRocky(state)) {
            return ROCKY_SPEED;
        }
        return super.getDestroySpeed(stack, state);
    }

    //? if >=1.21 {
    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return isRocky(state) || super.isCorrectToolForDrops(stack, state);
    }
    //?} else {
    /*@Override
    public boolean isCorrectToolForDrops(BlockState state) {
        return isRocky(state) || super.isCorrectToolForDrops(state);
    }
    *///?}

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        boolean result = super.mineBlock(stack, level, state, pos, entity);
        if (level.isClientSide() || !isBonusHarvest(state)) {
            return result;
        }
        ItemStack bonus = bonusDrop(state);
        if (!bonus.isEmpty()) {
            Block.popResource(level, pos, bonus);
            if (level.getRandom().nextFloat() < BONUS_DROP_CHANCE) {
                Block.popResource(level, pos, bonus.copy());
            }
        }
        level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.7F, 1.3F);
        return result;
    }

    private static ItemStack bonusDrop(BlockState state) {
        if (state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT)) {
            return new ItemStack(Items.KELP);
        }
        Item item = state.getBlock().asItem();
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    /**
     * 水中の岩をこじ開ける。水に接した岩へ右クリックすると、磯の恵みがまれに出る。
     * 同じ場所は60秒に1回だけ。
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        if (player == null || !isCrackable(state) || !isWatery(level, pos, player)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            //? if >=1.21.11 {
            /*return InteractionResult.SUCCESS;
            *///?} else {
            return InteractionResult.sidedSuccess(true);
            //?}
        }
        if (!tryRockCooldown(level, pos)) {
            //? if >=1.21.11 {
            /*return InteractionResult.SUCCESS;
            *///?} else {
            return InteractionResult.sidedSuccess(false);
            //?}
        }
        ItemStack stack = context.getItemInHand();
        //? if <1.21 {
        /*player.getCooldowns().addCooldown(this, 15);
        stack.hurtAndBreak(1, player, broken -> broken.broadcastBreakEvent(context.getHand()));
        *///?} else if <1.21.11 {
        player.getCooldowns().addCooldown(this, 15);
        stack.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        //?} else {
        /*player.getCooldowns().addCooldown(stack, 15);
        stack.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        *///?}
        level.playSound(null, pos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.7F, 1.25F);
        level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.8F, 1.15F);
        if (level instanceof ServerLevel server) {
            Vec3 center = Vec3.atCenterOf(pos.relative(context.getClickedFace()));
            server.sendParticles(ParticleTypes.BUBBLE, center.x, center.y, center.z,
                    8, 0.3D, 0.3D, 0.3D, 0.02D);
            server.sendParticles(ParticleTypes.CRIT, center.x, center.y, center.z,
                    4, 0.3D, 0.3D, 0.3D, 0.05D);
            dropRockLoot(level, pos, level.getRandom());
        }
        //? if >=1.21.11 {
        /*return InteractionResult.SUCCESS;
        *///?} else {
        return InteractionResult.sidedSuccess(false);
        //?}
    }

    private static void dropRockLoot(Level level, BlockPos pos, RandomSource random) {
        int roll = random.nextInt(100);
        if (roll < 93) {
            List<Item> pool = List.of(ModItems.CLAM.get(), ModItems.SCALLOP.get(),
                    ModItems.SEA_URCHIN.get(), ModItems.WAKAME.get(),
                    ModItems.TENGUSA.get(), ModItems.AMANORI.get());
            Block.popResource(level, pos, new ItemStack(pool.get(random.nextInt(pool.size())),
                    1 + random.nextInt(2)));
        } else if (roll < 98) {
            Block.popResource(level, pos, new ItemStack(Items.PRISMARINE_SHARD));
        } else {
            Block.popResource(level, pos, new ItemStack(Items.NAUTILUS_SHELL));
        }
    }

    /** 対象の6隣接かプレイヤーの居る場所が水か。 */
    private static boolean isWatery(Level level, BlockPos pos, Player player) {
        for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
            if (level.getFluidState(pos.relative(direction)).is(FluidTags.WATER)) {
                return true;
            }
        }
        return level.getFluidState(BlockPos.containing(player.getEyePosition())).is(FluidTags.WATER)
                || player.isEyeInFluid(FluidTags.WATER);
    }

    private static boolean tryRockCooldown(Level level, BlockPos pos) {
        long now = level.getGameTime();
        RockKey key = new RockKey(level.dimension(), pos);
        Long expiry = ROCK_COOLDOWNS.get(key);
        // ワールドを作り直すと時間が戻る。戻った記録は古い物として扱う。
        if (expiry != null && now < expiry && now >= expiry - ROCK_COOLDOWN_TICKS) {
            return false;
        }
        if (ROCK_COOLDOWNS.size() >= ROCK_COOLDOWN_LIMIT) {
            ROCK_COOLDOWNS.entrySet().removeIf(entry -> now >= entry.getValue());
            if (ROCK_COOLDOWNS.size() >= ROCK_COOLDOWN_LIMIT) {
                ROCK_COOLDOWNS.clear();
            }
        }
        ROCK_COOLDOWNS.put(key, now + ROCK_COOLDOWN_TICKS);
        return true;
    }

    /**
     * 水中の採掘ペナルティを打ち消す。バニラは「目が水中」で1/5、「空中（泳ぎ中）」でさらに1/5にする。
     * 磯ノミは水中が本領なので、その分を掛け戻す。全ローダーの BreakSpeed 補正から呼ぶ。
     */
    public static float compensateWaterPenalty(Player player, float speed) {
        if (!(player.getMainHandItem().getItem() instanceof IsoChiselItem)) {
            return speed;
        }
        if (!player.isEyeInFluid(FluidTags.WATER)) {
            return speed;
        }
        float result = speed * 5.0F;
        if (!player.onGround()) {
            result *= 5.0F;
        }
        return result;
    }
}
