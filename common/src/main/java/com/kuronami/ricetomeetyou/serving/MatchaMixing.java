package com.kuronami.ricetomeetyou.serving;

import java.util.Map;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModParticles;
import com.kuronami.ricetomeetyou.register.ModSounds;
import com.kuronami.ricetomeetyou.sound.SoundKit;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class MatchaMixing {

    //? if >=1.21.11 {
    /*public static final Identifier MIX_RECIPE =
    *///?} else {
    public static final ResourceLocation MIX_RECIPE =
    //?}
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "mix_matcha");
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "mix_matcha");
            //?}
    public static final TagKey<Item> HOT_WATER = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "hot_water"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "hot_water"));
            //?}
    public static final TagKey<Item> WHISKS = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "tools/whisks"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "tools/whisks"));
            //?}

    private MatchaMixing() {
    }

    public static boolean isChawan(VesselBlockEntity vessel) {
        return vessel.definition().id().equals("chawan");
    }

    public static boolean isHotWater(ItemStack stack) {
        return !stack.isEmpty() && stack.is(HOT_WATER);
    }

    public static boolean isWhisk(ItemStack stack) {
        return !stack.isEmpty() && stack.is(WHISKS);
    }

    public static boolean hasIngredients(VesselBlockEntity vessel) {
        if (!isChawan(vessel)) {
            return false;
        }
        boolean powder = false;
        boolean water = false;
        for (ItemStack stack : vessel.contents().placedItems()) {
            if (stack.getItem() == ModItems.MATCHA_POWDER.get()) {
                powder = true;
            }
            if (isHotWater(stack)) {
                water = true;
            }
        }
        return powder && water;
    }

    public static boolean startMix(Player player, Level level, BlockPos pos, VesselBlockEntity vessel) {
        if (!hasIngredients(vessel)) {
            return false;
        }
        WorkRecordManager.start(player.getUUID(), level.dimension(), pos, MIX_RECIPE, vessel.currentMaterials(),
                HandWorkType.MIX);
        SoundKit.play(level, pos, ModSounds.CHASEN_MIX.get(), SoundSource.BLOCKS, 0.85F, 1.0F,
                SoundKit.SPREAD_MECHANISM);
        return true;
    }

    public static ItemStack result(Quality quality) {
        ItemStack stack = new ItemStack(ModItems.MATCHA.get());
        ModDataComponents.setQuality(stack, quality);
        com.kuronami.ricetomeetyou.dish.DishFood.apply(stack);
        return stack;
    }

    public static void finish(VesselBlockEntity vessel, Quality quality) {
        Map<Integer, ItemStack> cells = vessel.contents().cellsForPersistence();
        cells.clear();
        cells.put(0, result(quality));
        vessel.markChanged();
        if (quality == Quality.SUPERB && vessel.getLevel() instanceof ServerLevel serverLevel) {
            BlockPos pos = vessel.getBlockPos();
            SoundKit.play(serverLevel, pos, ModSounds.HYOSHIGI_SUPERB.get(),
                    SoundSource.BLOCKS, 0.7F, 1.0F, SoundKit.SPREAD_UI);
            serverLevel.sendParticles(ModParticles.WASHOKU_SUPERB_GLINT.get(),
                    pos.getX() + 0.5D, pos.getY() + 0.45D, pos.getZ() + 0.5D,
                    4, 0.18D, 0.12D, 0.18D, 0.02D);
        }
    }
}
