package com.kuronami.ricetomeetyou.prep;

import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;

import net.minecraft.core.BlockPos;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * 調理台に置いた氷を、手に持った（または台に置いた）かき氷削り器で回して削る。
 * 石臼と同じ「回す」の型だが、削る時だけスキルチェックを出す（DESIGN 2.10、l.241）。
 */
public final class KakigoriShaving {

    //? if >=1.21.11 {
    /*public static final Identifier SHAVE_RECIPE =
    *///?} else {
    public static final ResourceLocation SHAVE_RECIPE =
    //?}
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "shave_ice");
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "shave_ice");
            //?}

    private KakigoriShaving() {
    }

    public static boolean isIce(ItemStack stack) {
        return !stack.isEmpty() && (PrepTags.isIce(stack)
                || stack.is(Items.ICE) || stack.is(Items.PACKED_ICE) || stack.is(Items.BLUE_ICE));
    }

    public static boolean isShaver(ItemStack stack) {
        return PrepTags.isShaver(stack);
    }

    public static boolean canShave(ItemStack material, ItemStack held, ItemStack tableTool) {
        return isIce(material) && (isShaver(held) || isShaver(tableTool));
    }

    public static boolean start(Player player, BlockPos pos, List<ItemStack> materials) {
        if (materials.isEmpty() || !isIce(materials.get(0))) {
            return false;
        }
        if (player.level().isClientSide()) {
            return true;
        }
        WorkRecordManager.start(player.getUUID(), player.level().dimension(), pos, SHAVE_RECIPE, materials,
                HandWorkType.SPIN, true);
        return true;
    }

    public static ItemStack result(Quality quality) {
        ItemStack ice = new ItemStack(ModItems.SHAVED_ICE.get());
        ModDataComponents.setQuality(ice, quality);
        return ice;
    }
}
