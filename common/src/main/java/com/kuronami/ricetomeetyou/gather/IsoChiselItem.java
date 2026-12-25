package com.kuronami.ricetomeetyou.gather;

import com.kuronami.ricetomeetyou.register.ModBlocks;

import java.util.ArrayList;
import java.util.List;

//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
//?} else {
/*// 1.20.1 は DiggerItem の Tier が属性を持つ。
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 磯ノミ（DESIGN 4.2.2「貝・ウニと素潜り」）。貝・ウニ・海藻専用の採取道具で、ほぼ一撃。
 * ツルハシ・素手でも獲れるが遅い。耐久は鉄のツルハシ程度（250）。
 * 付くエンチャントは効率強化と耐久力だけ（アイテムタグ enchantable/mining・durability で決まる）。
 */
//? if >=1.21.11 {
/*public final class IsoChiselItem extends Item {
*///?} else {
public final class IsoChiselItem extends DiggerItem {
//?}

    /** 貝・海藻を刈る速さ。 */
    public static final float RICH_SPEED = 18.0F;
    /** 増えて落ちる確率。 */
    private static final float BONUS_DROP_CHANCE = 0.35F;

    //? if >=1.21.11 {
    /*private static final ToolMaterial MATERIAL = new ToolMaterial(
            net.minecraft.tags.BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 12.0F, 1.0F, 14,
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
    public static boolean isRich(BlockState state) {
        return state.is(ShellfishTags.SHELLFISH)
                || state.is(ModBlocks.WAKAME.get()) || state.is(ModBlocks.TENGUSA.get())
                || state.is(ModBlocks.AMANORI.get())
                || state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT)
                || state.is(Blocks.SEAGRASS) || state.is(Blocks.TALL_SEAGRASS)
                || state.is(Blocks.SEA_PICKLE);
    }

    /** 縦に伸びる海藻（WAKAME・TENGUSA・バニラのコンブ）。 */
    private static boolean isTallSeaweed(BlockState state) {
        return state.is(ModBlocks.WAKAME.get()) || state.is(ModBlocks.TENGUSA.get())
                || state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (isRich(state)) {
            return RICH_SPEED;
        }
        return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        boolean result = super.mineBlock(stack, level, state, pos, entity);
        if (level.isClientSide()) {
            return result;
        }
        if (isTallSeaweed(state)) {
            List<BlockPos> positions = new ArrayList<>();
            List<BlockState> states = new ArrayList<>();
            BlockPos cursor = pos.above();
            for (int i = 0; i < 32; i++) {
                BlockState above = level.getBlockState(cursor);
                if (!SeaweedColumnCapture.isSameSeaweedColumn(state, above)) {
                    break;
                }
                positions.add(cursor);
                states.add(above);
                cursor = cursor.above();
            }
            int upperCount = positions.size();
            int wildCount = SeaweedColumnCapture.isWildHarvest(state) ? 1 : 0;
            for (BlockState above : states) {
                if (SeaweedColumnCapture.isWildHarvest(above)) {
                    wildCount++;
                }
            }
            for (int i = upperCount - 1; i >= 0; i--) {
                BlockPos upperPos = positions.get(i);
                level.setBlock(upperPos, level.getFluidState(upperPos).createLegacyBlock(),
                        Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
            if (upperCount > 0) {
                ItemStack drop = bonusDrop(state);
                if (!drop.isEmpty()) {
                    drop.setCount(upperCount);
                    SeaweedColumnCapture.deliverToWetsuitOrDrop(level, pos, entity, drop);
                }
            }
            if (wildCount > 0) {
                ItemStack bonus = bonusDrop(state);
                if (!bonus.isEmpty()) {
                    bonus.setCount(SeaweedColumnCapture.wildSeaweedBonusCount(wildCount, level.getRandom()));
                    SeaweedColumnCapture.deliverToWetsuitOrDrop(level, pos, entity, bonus);
                }
            }
            if (upperCount > 0 || wildCount > 0) {
                level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.7F, 1.3F);
            }
            return result;
        }
        if (state.is(ShellfishTags.SHELLFISH) || state.is(ModBlocks.AMANORI.get())) {
            if (!SeaweedColumnCapture.isWildHarvest(state)) {
                return result;
            }
            ItemStack bonus = bonusDrop(state);
            if (!bonus.isEmpty()) {
                SeaweedColumnCapture.deliverToWetsuitOrDrop(level, pos, entity, bonus);
                if (level.getRandom().nextFloat() < BONUS_DROP_CHANCE) {
                    SeaweedColumnCapture.deliverToWetsuitOrDrop(level, pos, entity, bonus.copy());
                }
            }
            level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.7F, 1.3F);
        }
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
     * 水中の採掘ペナルティを打ち消す。バニラは「目が水中」で1/5、「空中（泳ぎ中）」でさらに1/5にする。
     * 磯ノミは水中が本領なので、その分を掛け戻す。全ローダーの BreakSpeed 補正から呼ぶ。
     */
    public static float compensateWaterPenalty(Player player, BlockState state, float speed) {
        if (state == null || !isRich(state)) {
            return speed;
        }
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
