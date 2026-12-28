// versioned source
//? if >=1.21.11 && <26.4 {
/*package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.client.model.animal.squid.SquidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.GlowSquidRenderer;
import net.minecraft.client.renderer.entity.SquidRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.entity.animal.squid.Squid;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.lang.reflect.Field;
import java.util.Map;

@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
public final class SquidRendererHookLegacy {

    private static EntityRendererProvider<Squid> previousSquid;
    private static EntityRendererProvider<GlowSquid> previousGlow;

    private SquidRendererHookLegacy() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        if (previousSquid == null) {
            previousSquid = previous(EntityTypes.SQUID,
                    context -> new SquidRenderer<>(context,
                            new SquidModel(context.bakeLayer(ModelLayers.SQUID)),
                            new SquidModel(context.bakeLayer(ModelLayers.SQUID_BABY))));
            previousGlow = previous(EntityTypes.GLOW_SQUID,
                    context -> new GlowSquidRenderer(context,
                            new SquidModel(context.bakeLayer(ModelLayers.GLOW_SQUID)),
                            new SquidModel(context.bakeLayer(ModelLayers.GLOW_SQUID_BABY))));
        }
        EntityRendererProvider<Squid> squidFallback = previousSquid;
        EntityRendererProvider<GlowSquid> glowFallback = previousGlow;
        event.registerEntityRenderer(EntityTypes.SQUID,
                context -> new SquidRenderers.Renderer<Squid>(context, SquidRenderers.SQUID_LAYER,
                        SquidRenderers.SQUID_TEXTURE, false, squidFallback));
        event.registerEntityRenderer(EntityTypes.GLOW_SQUID,
                context -> new SquidRenderers.Renderer<GlowSquid>(context, SquidRenderers.GLOW_SQUID_LAYER,
                        SquidRenderers.GLOW_SQUID_TEXTURE, true, glowFallback));
    }

    @SuppressWarnings("unchecked")
    private static <T extends Squid> EntityRendererProvider<T> previous(EntityType<T> type,
            EntityRendererProvider<T> fallback) {
        try {
            Field field = net.minecraft.client.renderer.entity.EntityRenderers.class.getDeclaredField("PROVIDERS");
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
