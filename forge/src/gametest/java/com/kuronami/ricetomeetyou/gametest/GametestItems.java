package com.kuronami.ricetomeetyou.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class GametestItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, RiceToMeetYouGameTestMod.MOD_ID);

    public static final RegistryObject<Item> RICE =
            ITEMS.register("rice", () -> new Item(new Item.Properties()));
    /** {@code #c:crops/rice} だけに入る米。共通タグの受け口を確かめる。 */
    public static final RegistryObject<Item> CROP_RICE =
            ITEMS.register("crop_rice", () -> new Item(new Item.Properties()));
    /** {@code #c:foods/raw_tuna} だけに入る魚。魚種別の共通タグの受け口を確かめる。 */
    public static final RegistryObject<Item> TUNA_FISH =
            ITEMS.register("tuna_fish", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> UNKNOWN_FISH =
            ITEMS.register("unknown_fish", () -> new Item(new Item.Properties()));
    /** {@code #c:foods/raw_fish} だけに入り、ID に tuna を含む魚。魚種タグでなく ID の文字で鉄火にならないことを確かめる。 */
    public static final RegistryObject<Item> UNKNOWN_TUNA =
            ITEMS.register("unknown_tuna", () -> new Item(new Item.Properties()));
    /** {@code #c:foods/raw_fish} と {@code rice_to_meet_you:fish/bonito} だけに入る魚。捌き方を持たない魚種は知らない魚のままか。 */
    public static final RegistryObject<Item> BONITO_FISH =
            ITEMS.register("bonito_fish", () -> new Item(new Item.Properties()));
    /** ID が {@code salmon} で終わるだけの魚。名前だけでは鮭と名乗らないか。 */
    public static final RegistryObject<Item> SALMON =
            ITEMS.register("salmon", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> POT_INPUT =
            ITEMS.register("pot_input", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FRYER_INPUT =
            ITEMS.register("fryer_input", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GRILL_INPUT =
            ITEMS.register("grill_input", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ALT_STRAINER =
            ITEMS.register("alt_strainer", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> STONE_MILL_INPUT =
            ITEMS.register("stone_mill_input", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> DISH =
            ITEMS.register("dish", DummyDishItem::new);

    private GametestItems() {
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
