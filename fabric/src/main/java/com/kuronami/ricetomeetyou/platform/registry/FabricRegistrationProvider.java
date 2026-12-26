package com.kuronami.ricetomeetyou.platform.registry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

/** Fabric 実装: RegistrationProvider を Registry.register の即時登録でラップする。 */
public final class FabricRegistrationProvider<T> implements RegistrationProvider<T> {

    private final Registry<T> registry;
    private final String modid;
    private final List<RegistryHolder<T>> entries = new ArrayList<>();
    private final Collection<RegistryHolder<T>> entriesView = Collections.unmodifiableCollection(entries);

    //? if >=26.1 {
    /*private static final ThreadLocal<java.util.Deque<ResourceKey<net.minecraft.world.level.block.Block>>>
            PENDING_BLOCK_IDS = ThreadLocal.withInitial(java.util.ArrayDeque::new);

    public static ResourceKey<net.minecraft.world.level.block.Block> pendingBlockId() {
        return PENDING_BLOCK_IDS.get().peek();
    }

    private static final ThreadLocal<java.util.Deque<ResourceKey<net.minecraft.world.item.Item>>>
            PENDING_ITEM_IDS = ThreadLocal.withInitial(java.util.ArrayDeque::new);

    public static ResourceKey<net.minecraft.world.item.Item> pendingItemId() {
        return PENDING_ITEM_IDS.get().peek();
    }
    *///?}

    private FabricRegistrationProvider(Registry<T> registry, String modid) {
        this.registry = registry;
        this.modid = modid;
    }

    @Override
    public <R extends T> RegistryHolder<R> register(String name, Supplier<R> factory) {
        //? if >=1.21.11 {
        /*final Identifier id = Identifier.fromNamespaceAndPath(this.modid, name);
        *///?} else if >=1.21 {
        final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(this.modid, name);
        //?} else {
        /*final ResourceLocation id = com.kuronami.ricetomeetyou.compat.RL.of(this.modid, name);
        *///?}
        //? if >=26.1 {
        /*        R obj;
        if (this.registry == BuiltInRegistries.POINT_OF_INTEREST_TYPE) {
            net.minecraft.world.entity.ai.village.poi.PoiType poi =
                    (net.minecraft.world.entity.ai.village.poi.PoiType) factory.get();
            net.minecraft.core.Holder.Reference<net.minecraft.world.entity.ai.village.poi.PoiType> poiHolder =
                    Registry.registerForHolder(BuiltInRegistries.POINT_OF_INTEREST_TYPE, id, poi);
            for (net.minecraft.world.level.block.state.BlockState state : poi.matchingStates()) {
                com.kuronami.ricetomeetyou.mixin.PoiTypesAccessor.washoku$typeByState().putIfAbsent(state, poiHolder);
            }
            @SuppressWarnings("unchecked")
            R cast = (R) poiHolder.value();
            obj = cast;
        } else {
            @SuppressWarnings("unchecked")
            ResourceKey<net.minecraft.world.level.block.Block> blockKey =
                    (ResourceKey<net.minecraft.world.level.block.Block>) (ResourceKey<?>) ResourceKey.create(
                            net.minecraft.core.registries.Registries.BLOCK, id);
            @SuppressWarnings("unchecked")
            ResourceKey<net.minecraft.world.item.Item> itemKey =
                    (ResourceKey<net.minecraft.world.item.Item>) (ResourceKey<?>) ResourceKey.create(
                            net.minecraft.core.registries.Registries.ITEM, id);
            PENDING_BLOCK_IDS.get().push(blockKey);
            PENDING_ITEM_IDS.get().push(itemKey);
            try {
                obj = Registry.register(this.registry, id, factory.get());
            } finally {
                PENDING_BLOCK_IDS.get().pop();
                PENDING_ITEM_IDS.get().pop();
            }
        }
        *///?} else {
        final R obj;
        if (this.registry == BuiltInRegistries.POINT_OF_INTEREST_TYPE) {
            net.minecraft.world.entity.ai.village.poi.PoiType poi =
                    (net.minecraft.world.entity.ai.village.poi.PoiType) factory.get();
            net.minecraft.world.entity.ai.village.poi.PoiType registered =
                    net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper.register(
                            id, poi.maxTickets(), poi.validRange(), poi.matchingStates());
            @SuppressWarnings("unchecked")
            R cast = (R) registered;
            obj = cast;
        } else {
            obj = Registry.register(this.registry, id, factory.get());
        }
        //?}
        final RegistryHolder<R> holder = new Holder<>(id, obj);
        @SuppressWarnings("unchecked")
        final RegistryHolder<T> upcast = (RegistryHolder<T>) holder;
        this.entries.add(upcast);
        return holder;
    }

    @Override
    public Collection<RegistryHolder<T>> getEntries() {
        return this.entriesView;
    }

    //? if >=1.21.11 {
    /*private record Holder<T>(Identifier id, T value) implements RegistryHolder<T> {
    *///?} else {
    private record Holder<T>(ResourceLocation id, T value) implements RegistryHolder<T> {
    //?}

        @Override
        public T get() {
            return this.value;
        }

        @Override
        //? if >=1.21.11 {
        /*public Identifier getId() {
        *///?} else {
        public ResourceLocation getId() {
        //?}
            return this.id;
        }
    }

    public static final class Factory implements RegistrationProvider.Factory {

        @Override
        public <T> RegistrationProvider<T> create(ResourceKey<? extends Registry<T>> registryKey, String modid) {
            @SuppressWarnings("unchecked")
            //? if >=26.1 {
            /*final Registry<T> registry = (Registry<T>) (Registry<?>) BuiltInRegistries.REGISTRY
                    .getOptional(registryKey.identifier()).orElseThrow();
            *///?} else {
            final Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.get(registryKey.location());
            //?}

            if (registry == null) {
                //? if >=26.1 {
                /* throw new IllegalStateException("Registry " + registryKey.identifier() + " not found in the root registry");
                *///?} else {
                throw new IllegalStateException("Registry " + registryKey.location() + " not found in the root registry");
                //?}
            }
            return new FabricRegistrationProvider<>(registry, modid);
        }
    }
}
