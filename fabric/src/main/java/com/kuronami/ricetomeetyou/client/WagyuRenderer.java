package com.kuronami.ricetomeetyou.client;
//? if <26.4 {
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
//?}

import com.kuronami.ricetomeetyou.register.ModEntities;

import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.cow.Cow;
*///?} else {
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cow;
//?}

public final class WagyuRenderer {

    //? if >=1.21.11 {
    /*private static final Identifier ADULT_TEXTURE_26 =
            Identifier.fromNamespaceAndPath("rice_to_meet_you", "textures/entity/wagyu_26.png");
    private static final Identifier BABY_TEXTURE_26 =
            Identifier.fromNamespaceAndPath("rice_to_meet_you", "textures/entity/wagyu_baby_26.png");
    *///?} else {
    private static final ResourceLocation TEXTURE =
            //? if >=1.21 {
            ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "textures/entity/wagyu.png");
            //?} else {
            /* com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", "textures/entity/wagyu.png");
            *///?}
    //?}

    private WagyuRenderer() {
    }

    public static void register() {
        //? if >=26.4 {
        /*FabricClientRegistrar.entityRenderer(ModEntities.WAGYU, Renderer::new);
        *///?} else {
        EntityRendererRegistry.register(ModEntities.WAGYU.get(), Renderer::new);
        //?}
    }

    static final class Renderer extends CowRenderer {

        Renderer(EntityRendererProvider.Context context) {
            super(context);
        }

        //? if >=1.21.11 {
        /*@Override
        public void extractRenderState(Cow entity, net.minecraft.client.renderer.entity.state.CowRenderState state,
                float partialTick) {
            super.extractRenderState(entity, state, partialTick);
            entity.level().registryAccess().lookup(net.minecraft.core.registries.Registries.COW_VARIANT)
                    .flatMap(registry -> registry.get(net.minecraft.world.entity.animal.cow.CowVariants.TEMPERATE))
                    .ifPresent(holder -> state.variant = holder.value());
        }

        @Override
        public Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.CowRenderState state) {
            return state.isBaby ? BABY_TEXTURE_26 : ADULT_TEXTURE_26;
        }
        *///?} else {
        @Override
        public ResourceLocation getTextureLocation(Cow cow) {
            return TEXTURE;
        }
        //?}
    }
}
