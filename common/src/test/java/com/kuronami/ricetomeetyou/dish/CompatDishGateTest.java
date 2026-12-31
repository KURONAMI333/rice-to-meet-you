package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

class CompatDishGateTest {

    private static final List<String> COMPAT_IDS = List.of(
            "dragon_stone_grill",
            "botan_nabe",
            "crab_hamayaki",
            "cheese_katsudon",
            "wafu_omurice",
            "butter_corn_miso_ramen",
            "wagyu_wine_doteni",
            "choco_matcha_taiyaki",
            "fruit_daifuku_platter",
            "salad_udon",
            "arcane_starlight_yokan");

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        //? if >=1.21.11 {
        /*var registries = VanillaRegistries.createWorldLookup();
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries)
                .forEach(net.minecraft.core.component.DataComponentInitializers.PendingComponents::apply);
        *///?}
    }

    @Test
    void allCompatDishesAreLockedWhenAllTagsAreEmpty() {
        Predicate<TagKey<Item>> alwaysEmpty = tag -> false;
        for (String id : COMPAT_IDS) {
            assertTrue(CompatDishGate.isCompatDish(id), "expected compat dish: " + id);
            assertNotNull(CompatDishGate.requiredTag(id), "missing tag for: " + id);
            assertFalse(CompatDishGate.isUnlocked(id, alwaysEmpty), "expected locked: " + id);
            assertFalse(CompatDishGate.isUnlocked(RiceToMeetYou.MODID + ":" + id, alwaysEmpty),
                    "expected locked with namespace: " + id);
        }
    }

    @Test
    void onlyMatchingCompatDishIsUnlockedWhenOneTagHasElements() {
        for (String target : COMPAT_IDS) {
            TagKey<Item> targetTag = CompatDishGate.requiredTag(target);
            Predicate<TagKey<Item>> hasTarget = tag -> tag.equals(targetTag);
            for (String candidate : COMPAT_IDS) {
                boolean unlocked = CompatDishGate.isUnlocked(candidate, hasTarget);
                assertEquals(target.equals(candidate), unlocked,
                        "mismatch for target=" + target + " candidate=" + candidate);
            }
        }
    }

    @Test
    void regularAndFantasyDishesAreAlwaysUnlocked() {
        Predicate<TagKey<Item>> alwaysEmpty = tag -> false;
        for (FixedDish dish : W100Dishes.FANTASY) {
            assertFalse(CompatDishGate.isCompatDish(dish.id()), "fantasy dish must not be gated: " + dish.id());
            assertTrue(CompatDishGate.isUnlocked(dish.id(), alwaysEmpty), "fantasy dish locked: " + dish.id());
        }
        assertTrue(CompatDishGate.isUnlocked("rice_to_meet_you:salmon_nigiri", alwaysEmpty));
        assertTrue(CompatDishGate.isUnlocked("minecraft:apple", alwaysEmpty));
        assertTrue(CompatDishGate.isUnlocked((String) null, alwaysEmpty));
        assertTrue(CompatDishGate.isUnlocked("", alwaysEmpty));
    }

    @Test
    void unboundTagsAndNullHoldersReturnLockedWithoutThrowing() {
        for (String id : COMPAT_IDS) {
            assertFalse(CompatDishGate.isUnlocked(id, (HolderLookup.Provider) null),
                    "unbound null holders must lock compat dish: " + id);
        }
        assertTrue(CompatDishGate.isUnlocked("rice_to_meet_you:blaze_spicy_ramen", (HolderLookup.Provider) null));
        Predicate<TagKey<Item>> throwsUnbound = tag -> {
            throw new IllegalStateException("tags not bound");
        };
        assertFalse(CompatDishGate.isUnlocked("dragon_stone_grill", throwsUnbound));
        assertNotNull(CompatDishGate.lockedStacks(null));
    }

    @Test
    void holderLookupProviderControlsUnlockingByTagSize() {
        TagKey<Item> botanTag = CompatDishGate.requiredTag("botan_nabe");
        //? if >=1.21.11 {
        /*HolderLookup.RegistryLookup<Item> baseLookup = VanillaRegistries.createWorldLookup().lookupOrThrow(Registries.ITEM);
        *///?} else {
        HolderLookup.RegistryLookup<Item> baseLookup = BuiltInRegistries.ITEM.asLookup();
        //?}
        HolderLookup.RegistryLookup<Item> itemLookup = new HolderLookup.RegistryLookup.Delegate<>() {
            @Override
            //? if >=1.21 {
            public HolderLookup.RegistryLookup<Item> parent() {
                return baseLookup;
            }
            //?} else {
            /*protected HolderLookup.RegistryLookup<Item> parent() {
                return baseLookup;
            }
            *///?}

            @Override
            public Optional<HolderSet.Named<Item>> get(TagKey<Item> tagKey) {
                List<Holder<Item>> items = tagKey.equals(botanTag)
                        ? List.of(BuiltInRegistries.ITEM.wrapAsHolder(Items.PORKCHOP))
                        : List.of();
                return Optional.of(createNamedSet(baseLookup, tagKey, items));
            }
        };
        HolderLookup.Provider holders = HolderLookup.Provider.create(Stream.of(itemLookup));

        assertEquals(1, holders.lookupOrThrow(Registries.ITEM).get(botanTag).orElseThrow().size());
        assertTrue(CompatDishGate.isUnlocked("botan_nabe", holders));
        assertFalse(CompatDishGate.isUnlocked("dragon_stone_grill", holders));
        assertTrue(CompatDishGate.isUnlocked("blaze_spicy_ramen", holders));
        assertEquals(11, CompatDishGate.requiredTag("arcane_starlight_yokan") != null ? COMPAT_IDS.size() : 0);
    }

    @SuppressWarnings("unchecked")
    private static HolderSet.Named<Item> createNamedSet(HolderOwner<Item> owner, TagKey<Item> tagKey,
                                                        List<Holder<Item>> items) {
        try {
            var ctor = HolderSet.Named.class.getDeclaredConstructor(HolderOwner.class, TagKey.class);
            ctor.setAccessible(true);
            HolderSet.Named<Item> named = (HolderSet.Named<Item>) ctor.newInstance(owner, tagKey);
            if (!items.isEmpty()) {
                var bind = HolderSet.Named.class.getDeclaredMethod("bind", List.class);
                bind.setAccessible(true);
                bind.invoke(named, items);
            }
            return named;
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
