package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.work.HandWorkSoundPhase;
import com.kuronami.ricetomeetyou.work.HandWorkStyle;
import com.kuronami.ricetomeetyou.work.HandWorkType;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {

    public static final RegistrationProvider<SoundEvent> SOUNDS =
            RegistrationProvider.get(Registries.SOUND_EVENT, RiceToMeetYou.MODID);

    public static final RegistryHolder<SoundEvent> SHITATSUZUMI = SOUNDS.register("shitatsuzumi",
            () -> SoundEvent.createVariableRangeEvent(
                    //? if >=1.21.11 {
                    /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "shitatsuzumi")));
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "shitatsuzumi")));
                    //?}

    public static final RegistryHolder<SoundEvent> CHASEN_MIX = SOUNDS.register("chasen_mix",
            () -> SoundEvent.createVariableRangeEvent(
                    //? if >=1.21.11 {
                    /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "chasen_mix")));
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "chasen_mix")));
                    //?}

    private static RegistryHolder<SoundEvent> handWork(String id) {
        return SOUNDS.register(id,
                () -> SoundEvent.createVariableRangeEvent(
                        //? if >=1.21.11 {
                        /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, id)));
                        *///?} else {
                        com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, id)));
                        //?}
    }

    public static final RegistryHolder<SoundEvent> HANDWORK_GRIP_START = handWork("handwork_grip_start");
    public static final RegistryHolder<SoundEvent> HANDWORK_GRIP_NEEDLE = handWork("handwork_grip_needle");
    public static final RegistryHolder<SoundEvent> HANDWORK_GRIP_COMPLETE = handWork("handwork_grip_complete");
    public static final RegistryHolder<SoundEvent> HANDWORK_CUT_START = handWork("handwork_cut_start");
    public static final RegistryHolder<SoundEvent> HANDWORK_CUT_NEEDLE = handWork("handwork_cut_needle");
    public static final RegistryHolder<SoundEvent> HANDWORK_CUT_COMPLETE = handWork("handwork_cut_complete");
    public static final RegistryHolder<SoundEvent> HANDWORK_TURN_START = handWork("handwork_turn_start");
    public static final RegistryHolder<SoundEvent> HANDWORK_TURN_NEEDLE = handWork("handwork_turn_needle");
    public static final RegistryHolder<SoundEvent> HANDWORK_TURN_COMPLETE = handWork("handwork_turn_complete");
    public static final RegistryHolder<SoundEvent> HANDWORK_LIFT_START = handWork("handwork_lift_start");
    public static final RegistryHolder<SoundEvent> HANDWORK_LIFT_NEEDLE = handWork("handwork_lift_needle");
    public static final RegistryHolder<SoundEvent> HANDWORK_LIFT_COMPLETE = handWork("handwork_lift_complete");
    public static final RegistryHolder<SoundEvent> HANDWORK_MIX_START = handWork("handwork_mix_start");
    public static final RegistryHolder<SoundEvent> HANDWORK_MIX_NEEDLE = handWork("handwork_mix_needle");
    public static final RegistryHolder<SoundEvent> HANDWORK_MIX_COMPLETE = handWork("handwork_mix_complete");
    public static final RegistryHolder<SoundEvent> HANDWORK_SPIN_START = handWork("handwork_spin_start");
    public static final RegistryHolder<SoundEvent> HANDWORK_SPIN_NEEDLE = handWork("handwork_spin_needle");
    public static final RegistryHolder<SoundEvent> HANDWORK_SPIN_COMPLETE = handWork("handwork_spin_complete");
    public static final RegistryHolder<SoundEvent> HANDWORK_POUND_START = handWork("handwork_pound_start");
    public static final RegistryHolder<SoundEvent> HANDWORK_POUND_NEEDLE = handWork("handwork_pound_needle");
    public static final RegistryHolder<SoundEvent> HANDWORK_POUND_COMPLETE = handWork("handwork_pound_complete");
    public static final RegistryHolder<SoundEvent> FRY_SIZZLE = handWork("fry_sizzle");
    public static final RegistryHolder<SoundEvent> POT_SIMMER = handWork("pot_simmer");
    public static final RegistryHolder<SoundEvent> HYOSHIGI_COMPLETE = handWork("hyoshigi_complete");

    private ModSounds() {
    }

    public static SoundEvent handWorkSound(HandWorkType type, HandWorkSoundPhase phase) {
        //? if >=1.21.11 {
        /*return BuiltInRegistries.SOUND_EVENT.get(
                Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, HandWorkStyle.of(type).soundId(phase)))
                .map(h -> h.value()).orElseThrow();
        *///?} else {
        return BuiltInRegistries.SOUND_EVENT.get(
                com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, HandWorkStyle.of(type).soundId(phase)));
        //?}
    }

    public static void init() {
    }
}
