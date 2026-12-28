// versioned source
//? if >=26.4 {
/*package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class FabricClientRegistrar {

    private FabricClientRegistrar() {
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static <E extends Entity> void entityRenderer(RegistryHolder<? extends EntityType<?>> holder,
            EntityRendererProvider<E> provider) {
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER,
                ResourceKey.create(ClientRegistries.ENTITY_RENDERER, holder.getId()),
                (EntityRendererProvider) provider);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static <E extends Entity> void entityRenderer(EntityType<E> type,
            EntityRendererProvider<E> provider) {
        ResourceKey key = ResourceKey.create(ClientRegistries.ENTITY_RENDERER,
                BuiltInRegistries.ENTITY_TYPE.getKey(type));
        var existing = BuiltInClientRegistries.ENTITY_RENDERER.get(key);
        if (existing.isEmpty()) {
            Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, key, (EntityRendererProvider) provider);
            return;
        }
        try {
            java.lang.reflect.Method bind = net.minecraft.core.Holder.Reference.class
                    .getDeclaredMethod("bindValue", Object.class);
            bind.setAccessible(true);
            bind.invoke(existing.get(), provider);
        } catch (ReflectiveOperationException | RuntimeException e) {
            com.kuronami.ricetomeetyou.RiceToMeetYou.LOGGER.warn(
                    "Could not replace entity renderer for {}", key.identifier(), e);
        }
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static <B extends BlockEntity, S extends BlockEntityRenderState> void blockEntityRenderer(
            RegistryHolder<? extends BlockEntityType<?>> holder,
            BlockEntityRendererProvider<B, S> provider) {
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
                ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, holder.getId()),
                (BlockEntityRendererProvider) provider);
    }

    @SuppressWarnings("unchecked")
    public static <T extends Entity> EntityRendererProvider<T> previousEntityRenderer(EntityType<T> type,
            EntityRendererProvider<T> fallback) {
        EntityRendererProvider<?> provider = BuiltInClientRegistries.ENTITY_RENDERER.getValue(
                ResourceKey.create(ClientRegistries.ENTITY_RENDERER,
                        BuiltInRegistries.ENTITY_TYPE.getKey(type)));
        return provider != null ? (EntityRendererProvider<T>) provider : fallback;
    }
}
*///?} else if >=1.21.11 {
/*package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.lang.reflect.Field;
import java.util.Map;

public final class FabricClientRegistrar {

    private FabricClientRegistrar() {
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static <E extends Entity> void entityRenderer(RegistryHolder<? extends EntityType<?>> holder,
            EntityRendererProvider<E> provider) {
        EntityRendererRegistry.register((EntityType) holder.get(), (EntityRendererProvider) provider);
    }

    public static <E extends Entity> void entityRenderer(EntityType<E> type,
            EntityRendererProvider<E> provider) {
        EntityRendererRegistry.register(type, provider);
    }

    @SuppressWarnings("unchecked")
    public static <T extends Entity> EntityRendererProvider<T> previousEntityRenderer(EntityType<T> type,
            EntityRendererProvider<T> fallback) {
        try {
            Field field = EntityRenderers.class.getDeclaredField("PROVIDERS");
            field.setAccessible(true);
            Object found = ((Map<EntityType<?>, EntityRendererProvider<?>>) field.get(null)).get(type);
            if (found != null) {
                return (EntityRendererProvider<T>) found;
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            RiceToMeetYou.LOGGER.warn("Could not read the previous squid renderer; using the vanilla one", e);
        }
        return fallback;
    }
}
*///?}
