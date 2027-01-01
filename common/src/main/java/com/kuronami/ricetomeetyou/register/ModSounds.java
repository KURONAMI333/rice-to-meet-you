package com.kuronami.ricetomeetyou.register;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.sound.SoundKit;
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
    public static final RegistryHolder<SoundEvent> FRY_DROP = handWork("fry_drop");
    public static final RegistryHolder<SoundEvent> POT_SIMMER = handWork("pot_simmer");
    public static final RegistryHolder<SoundEvent> HYOSHIGI_COMPLETE = handWork("hyoshigi_complete");
    public static final RegistryHolder<SoundEvent> DONABE_LID_OPEN = handWork("donabe_lid_open");
    public static final RegistryHolder<SoundEvent> DONABE_LID_CLOSE = handWork("donabe_lid_close");
    public static final RegistryHolder<SoundEvent> HARPOON_ROPE_REEL = handWork("harpoon_rope_reel");
    public static final RegistryHolder<SoundEvent> HYOSHIGI_SUPERB = handWork("hyoshigi_superb");

    public static final RegistryHolder<SoundEvent> HANDWORK_GRIP_START_LAYER = handWork("handwork_grip_start_layer");
    public static final RegistryHolder<SoundEvent> HANDWORK_GRIP_NEEDLE_LAYER = handWork("handwork_grip_needle_layer");
    public static final RegistryHolder<SoundEvent> HANDWORK_GRIP_COMPLETE_LAYER = handWork("handwork_grip_complete_layer");
    public static final RegistryHolder<SoundEvent> HANDWORK_CUT_START_LAYER = handWork("handwork_cut_start_layer");
    public static final RegistryHolder<SoundEvent> HANDWORK_TURN_START_LAYER = handWork("handwork_turn_start_layer");
    public static final RegistryHolder<SoundEvent> HANDWORK_TURN_NEEDLE_LAYER = handWork("handwork_turn_needle_layer");
    public static final RegistryHolder<SoundEvent> HANDWORK_LIFT_START_LAYER = handWork("handwork_lift_start_layer");
    public static final RegistryHolder<SoundEvent> HANDWORK_LIFT_NEEDLE_LAYER = handWork("handwork_lift_needle_layer");
    public static final RegistryHolder<SoundEvent> HANDWORK_LIFT_COMPLETE_LAYER = handWork("handwork_lift_complete_layer");
    public static final RegistryHolder<SoundEvent> HANDWORK_MIX_START_LAYER = handWork("handwork_mix_start_layer");
    public static final RegistryHolder<SoundEvent> HANDWORK_MIX_NEEDLE_LAYER = handWork("handwork_mix_needle_layer");
    public static final RegistryHolder<SoundEvent> HANDWORK_MIX_COMPLETE_LAYER = handWork("handwork_mix_complete_layer");
    public static final RegistryHolder<SoundEvent> SHITATSUZUMI_CHIME_LAYER = handWork("shitatsuzumi_chime_layer");
    public static final RegistryHolder<SoundEvent> MUSIC_DISC_RICE_TO_MEET_YOU = handWork("music_disc.rice_to_meet_you");

    private ModSounds() {
    }

    private static SoundEvent soundEvent(String id) {
        //? if >=1.21.11 {
        /*return BuiltInRegistries.SOUND_EVENT.get(Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, id))
                .map(h -> h.value()).orElseThrow();
        *///?} else {
        return BuiltInRegistries.SOUND_EVENT.get(com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, id));
        //?}
    }

    public static SoundEvent handWorkSound(HandWorkType type, HandWorkSoundPhase phase) {
        return soundEvent(HandWorkStyle.of(type).soundId(phase));
    }

    /** The main cue plus its Tier 1 accent layer (delayed per sound_direction.yaml), if any. */
    public static List<SoundKit.Layer> handWorkLayers(HandWorkType type, HandWorkSoundPhase phase) {
        HandWorkStyle style = HandWorkStyle.of(type);
        List<SoundKit.Layer> layers = new ArrayList<>(2);
        layers.add(new SoundKit.Layer(soundEvent(style.soundId(phase)), 0));
        int delay = style.extraLayerDelay(phase);
        if (delay >= 0) {
            layers.add(new SoundKit.Layer(soundEvent(style.layerSoundId(phase)), delay));
        }
        return List.copyOf(layers);
    }

    public static void init() {
    }
}
