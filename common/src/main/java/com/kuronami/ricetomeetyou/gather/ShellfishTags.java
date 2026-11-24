package com.kuronami.ricetomeetyou.gather;

import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/** 貝・ウニのブロック。磯ノミの適正範囲と、磯メガネ（P2-2b）が見つける対象。 */
public final class ShellfishTags {

    public static final TagKey<Block> SHELLFISH = TagKey.create(Registries.BLOCK,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath("rice_to_meet_you", "shellfish"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", "shellfish"));
            //?}

    private ShellfishTags() {
    }
}
