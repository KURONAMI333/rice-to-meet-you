// versioned source
//? if >=26.4 {
/*package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.entity.animal.squid.Squid;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.lang.reflect.Field;
import java.util.Map;

public final class SquidRendererHook264 {

    private SquidRendererHook264() {
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.AddLayers event) {
        EntityRendererProvider.Context context = event.getContext();
        try {
            Field field = net.minecraft.client.renderer.entity.EntityRenderDispatcher.class
                    .getDeclaredField("renderers");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<EntityType<?>, EntityRenderer<?, ?>> current =
                    (Map<EntityType<?>, EntityRenderer<?, ?>>) field
                            .get(context.getEntityRenderDispatcher());
            EntityRenderer<?, ?> vanillaSquid = current.get(EntityTypes.SQUID);
            EntityRenderer<?, ?> vanillaGlow = current.get(EntityTypes.GLOW_SQUID);
            if (vanillaSquid == null || vanillaGlow == null) {
                RiceToMeetYou.LOGGER.warn("Could not find the vanilla squid renderers to wrap");
                return;
            }
            EntityRendererProvider<Squid> squidFallback = ctx -> (EntityRenderer<Squid, ?>) vanillaSquid;
            EntityRendererProvider<GlowSquid> glowFallback = ctx -> (EntityRenderer<GlowSquid, ?>) vanillaGlow;
            Map<EntityType<?>, EntityRenderer<?, ?>> updated = new java.util.HashMap<>(current);
            updated.put(EntityTypes.SQUID,
                    new SquidRenderers.Renderer<Squid>(context, SquidRenderers.SQUID_LAYER,
                            SquidRenderers.SQUID_TEXTURE, false, squidFallback));
            updated.put(EntityTypes.GLOW_SQUID,
                    new SquidRenderers.Renderer<GlowSquid>(context, SquidRenderers.GLOW_SQUID_LAYER,
                            SquidRenderers.GLOW_SQUID_TEXTURE, true, glowFallback));
            field.set(context.getEntityRenderDispatcher(), java.util.Collections.unmodifiableMap(updated));
        } catch (ReflectiveOperationException | RuntimeException e) {
            RiceToMeetYou.LOGGER.warn("Could not replace the vanilla squid renderers", e);
        }
    }
}
*///?}
