package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

//? if >=26.4 {
/*import com.mojang.serialization.MapCodec;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister;
*///?}

/** 26.4 のクライアント登録はイベントではなく DeferredRegister を mod bus へ bind する。 */
public final class NeoForgeClientRegistrar {

    //? if >=26.4 {
    /*private static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS =
            DependentDeferredRegister.createEntityRenderers(RiceToMeetYou.MODID);
    private static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS =
            DependentDeferredRegister.createBlockEntityRenderers(RiceToMeetYou.MODID);
    private static final DependentDeferredRegister.MenuScreen MENU_SCREENS =
            DependentDeferredRegister.createMenuScreens(RiceToMeetYou.MODID);
    private static final DependentDeferredRegister.ParticleProviders PARTICLE_PROVIDERS =
            DependentDeferredRegister.createParticleProviders(RiceToMeetYou.MODID);
    private static final DeferredRegister<MapCodec<? extends RangeSelectItemModelProperty>> RANGE_PROPERTIES =
            DeferredRegister.create(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, RiceToMeetYou.MODID);

    public static void register(IEventBus modEventBus) {
        ENTITY_RENDERERS.register(modEventBus);
        BLOCK_ENTITY_RENDERERS.register(modEventBus);
        MENU_SCREENS.register(modEventBus);
        PARTICLE_PROVIDERS.register(modEventBus);
        RANGE_PROPERTIES.register(modEventBus);

        FishRenderers.register();
        ThrownHarpoonRenderers.register();
        FishTankRenderers.register();
        WagyuRenderer.register();
        SeatRenderers.register();
        StorageRenderers.registerRenderers();
        PrepTableRenderers.register();
        VesselRenderers.register();
        DeviceRenderers.registerRenderers();
        ServingScreens.register();
        EffectParticleProviders.register();
        OrderSheetProperties264.register();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <E extends Entity> void entityRenderer(RegistryHolder<? extends EntityType<?>> holder,
            EntityRendererProvider<E> provider) {
        ENTITY_RENDERERS.register(holder.getId().getPath(), () -> (EntityRendererProvider) provider);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <B extends net.minecraft.world.level.block.entity.BlockEntity, S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void blockEntityRenderer(
            RegistryHolder<? extends BlockEntityType<?>> holder, BlockEntityRendererProvider<B, S> provider) {
        BLOCK_ENTITY_RENDERERS.register(holder.getId().getPath(), () -> (BlockEntityRendererProvider) provider);
    }

    public static <M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> void menuScreen(
            RegistryHolder<? extends MenuType<M>> holder, MenuScreens.ScreenConstructor<M, S> constructor) {
        MENU_SCREENS.register(holder.getId().getPath(), () -> constructor);
    }

    public static <O extends ParticleOptions> void spriteParticle(
            RegistryHolder<? extends ParticleType<O>> holder,
            ParticleResources.SpriteParticleRegistration<O> registration) {
        PARTICLE_PROVIDERS.register(holder.getId().getPath(),
                () -> ParticleResources.instantiateSpriteParticleRegistration(holder.get(), registration));
    }

    public static void rangeProperty(Identifier id,
            MapCodec<? extends RangeSelectItemModelProperty> codec) {
        RANGE_PROPERTIES.register(id.getPath(), () -> codec);
    }
    *///?}

    private NeoForgeClientRegistrar() {
    }
}
