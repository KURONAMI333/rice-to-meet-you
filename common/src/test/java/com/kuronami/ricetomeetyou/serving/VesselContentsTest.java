package com.kuronami.ricetomeetyou.serving;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

class VesselContentsTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        //? if >=1.21.11 {
        /*var registries = net.minecraft.data.registries.VanillaRegistries.createWorldLookup();
        net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries)
                .forEach(net.minecraft.core.component.DataComponentInitializers.PendingComponents::apply);
        *///?}
    }

    @Test
    void multiBitePlateDishDecrementsUntilFinalBiteAndBlocksTakeWhilePartial() {
        VesselContents contents = new VesselContents(VesselCatalog.PLATE,
                stack -> "rice_to_meet_you:salt_onigiri", stack -> 4);
        assertTrue(contents.place(0.1F, 0.1F, new ItemStack(Items.COOKED_PORKCHOP)));
        assertEquals(4, contents.maxPortions(0));
        assertEquals(4, contents.bitesRemaining(0));
        assertFalse(contents.isPartiallyEaten(0));

        // 1口目: 4 -> 3（盤面に残り、回収不可になる）
        VesselContents.BiteResult b1 = contents.biteAt(0);
        assertFalse(b1.isEmpty());
        assertEquals(4, b1.maxPortions());
        assertEquals(3, b1.remainingAfter());
        assertFalse(b1.finished());
        assertEquals(3, contents.bitesRemaining(0));
        assertTrue(contents.isPartiallyEaten(0));
        assertFalse(contents.isEmpty());
        assertTrue(contents.take(0).isEmpty(), "partially eaten dish must not be takeable");

        // 2口目: 3 -> 2
        VesselContents.BiteResult b2 = contents.biteAt(0);
        assertEquals(2, b2.remainingAfter());
        assertFalse(b2.finished());
        assertTrue(contents.take(0).isEmpty());

        // 3口目: 2 -> 1
        VesselContents.BiteResult b3 = contents.biteAt(0);
        assertEquals(1, b3.remainingAfter());
        assertFalse(b3.finished());
        assertTrue(contents.take(0).isEmpty());

        // 4口目（最後の一口）: 1 -> 0、セル除去
        VesselContents.BiteResult b4 = contents.biteAt(0);
        assertEquals(0, b4.remainingAfter());
        assertTrue(b4.finished());
        assertTrue(contents.isEmpty());
        assertEquals(0, contents.bitesRemaining(0));
        assertFalse(contents.isPartiallyEaten(0));
    }

    @Test
    void untouchedMultiBiteDishCanStillBeTakenWithoutDuplication() {
        VesselContents contents = new VesselContents(VesselCatalog.PLATE,
                stack -> "rice_to_meet_you:salt_onigiri", stack -> 4);
        assertTrue(contents.place(0.1F, 0.1F, new ItemStack(Items.COOKED_BEEF)));
        assertFalse(contents.isPartiallyEaten(0));

        ItemStack taken = contents.take(0);
        assertFalse(taken.isEmpty());
        assertTrue(contents.isEmpty());
        assertTrue(contents.bitesForPersistence().isEmpty());
    }

    @Test
    void donabeDishAlwaysFinishesInSingleBite() {
        VesselContents contents = new VesselContents(VesselCatalog.DONABE,
                stack -> "rice_to_meet_you:sukiyaki");
        assertTrue(contents.place(0.2F, 0.2F, new ItemStack(Items.COOKED_BEEF)));
        assertEquals(1, contents.maxPortions(0));
        assertEquals(1, contents.bitesRemaining(0));

        VesselContents.BiteResult bite = contents.biteNext();
        assertTrue(bite.finished());
        assertEquals(0, bite.remainingAfter());
        assertTrue(contents.isEmpty());
    }

    @Test
    void persistenceRestoreAndReplaceAllResetBites() {
        VesselContents contents = new VesselContents(VesselCatalog.DONBURI,
                stack -> "rice_to_meet_you:tonkotsu_ramen", stack -> 3);
        assertTrue(contents.place(0.1F, 0.1F, new ItemStack(Items.MUSHROOM_STEW)));
        contents.setBitesRemaining(0, 2);
        assertEquals(2, contents.bitesRemaining(0));
        assertTrue(contents.isPartiallyEaten(0));
        assertEquals(2, contents.bitesForPersistence().get(0));

        // 未記録（満タン）へ戻すと bitesForPersistence から消える
        contents.setBitesRemaining(0, 3);
        assertFalse(contents.isPartiallyEaten(0));
        assertFalse(contents.bitesForPersistence().containsKey(0));

        // replaceAll は bitesLeft をクリアする
        contents.biteNext();
        assertTrue(contents.isPartiallyEaten(0));
        contents.replaceAll(new ItemStack(Items.MUSHROOM_STEW));
        assertFalse(contents.isPartiallyEaten(0));
        assertEquals(3, contents.bitesRemaining(0));
    }
}
