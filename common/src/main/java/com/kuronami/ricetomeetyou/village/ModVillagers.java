package com.kuronami.ricetomeetyou.village;

import com.google.common.collect.ImmutableSet;
import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.register.ModBlocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
//? if >=26.3 {
/*import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;
*///?} else {
import net.minecraft.world.entity.npc.VillagerProfession;
//?}
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;

/**
 * 村の職業「料理人（washoku_chef）」と専用仕事場 POI（調理台）の登録。
 *
 * <p>バニラや他村MODの既存POI・既存職業には一切触れず、本MOD専用の調理台（prep_table）のみを
 * 仕事場として登録する。
 */
public final class ModVillagers {

    public static final String CHEF_ID = "washoku_chef";

    public static final ResourceKey<PoiType> WASHOKU_CHEF_POI_KEY = ResourceKey.create(
            Registries.POINT_OF_INTEREST_TYPE,
            //? if >=26.3 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, CHEF_ID));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, CHEF_ID));
            //?}

    private static final RegistrationProvider<PoiType> POI_TYPES =
            RegistrationProvider.get(Registries.POINT_OF_INTEREST_TYPE, RiceToMeetYou.MODID);

    private static final RegistrationProvider<VillagerProfession> PROFESSIONS =
            RegistrationProvider.get(Registries.VILLAGER_PROFESSION, RiceToMeetYou.MODID);

    public static final RegistryHolder<PoiType> WASHOKU_CHEF_POI = POI_TYPES.register(
            CHEF_ID,
            () -> new PoiType(
                    ImmutableSet.copyOf(ModBlocks.PREP_TABLE.get().getStateDefinition().getPossibleStates()),
                    1,
                    1));

    public static final RegistryHolder<VillagerProfession> WASHOKU_CHEF = PROFESSIONS.register(
            CHEF_ID,
            ModVillagers::createChefProfession);

    private ModVillagers() {
    }

    public static void init() {
        // クラス初期化で POI と職業を登録する
    }

    private static VillagerProfession createChefProfession() {
        //? if >=26.3 {
        /*Int2ObjectMap<ResourceKey<TradeSet>> tradeSets = new Int2ObjectOpenHashMap<>();
        for (int level = 1; level <= 5; level++) {
            tradeSets.put(level, ResourceKey.create(
                    Registries.TRADE_SET,
                    Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, CHEF_ID + "/level_" + level)));
        }
        return new VillagerProfession(
                Component.translatable("entity.minecraft.villager." + RiceToMeetYou.MODID + "." + CHEF_ID),
                holder -> holder.is(WASHOKU_CHEF_POI_KEY),
                holder -> holder.is(WASHOKU_CHEF_POI_KEY),
                ImmutableSet.of(),
                ImmutableSet.of(),
                SoundEvents.VILLAGER_WORK_BUTCHER,
                tradeSets);
        *///?} else {
        return new VillagerProfession(
                CHEF_ID,
                holder -> holder.is(WASHOKU_CHEF_POI_KEY),
                holder -> holder.is(WASHOKU_CHEF_POI_KEY),
                ImmutableSet.of(),
                ImmutableSet.of(),
                SoundEvents.VILLAGER_WORK_BUTCHER);
        //?}
    }
}
