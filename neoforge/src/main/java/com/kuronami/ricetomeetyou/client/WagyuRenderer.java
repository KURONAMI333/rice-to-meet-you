package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.register.ModEntities;

import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cow;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class WagyuRenderer {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "textures/entity/wagyu.png");

    private WagyuRenderer() {
    }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.WAGYU.get(), Renderer::new);
    }

    static final class Renderer extends CowRenderer {

        Renderer(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public ResourceLocation getTextureLocation(Cow cow) {
            return TEXTURE;
        }
    }
}
