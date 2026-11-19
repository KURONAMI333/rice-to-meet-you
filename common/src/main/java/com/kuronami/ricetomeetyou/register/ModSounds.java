package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {

    public static final RegistrationProvider<SoundEvent> SOUNDS =
            RegistrationProvider.get(Registries.SOUND_EVENT, RiceToMeetYou.MODID);

    public static final RegistryHolder<SoundEvent> SHITATSUZUMI = SOUNDS.register("shitatsuzumi",
            () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "shitatsuzumi")));

    public static final RegistryHolder<SoundEvent> CHASEN_MIX = SOUNDS.register("chasen_mix",
            () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "chasen_mix")));

    private ModSounds() {
    }

    public static void init() {
    }
}
