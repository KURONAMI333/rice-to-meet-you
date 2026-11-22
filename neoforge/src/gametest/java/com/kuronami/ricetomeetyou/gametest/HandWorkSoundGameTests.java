package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.network.WorkNetwork;
import com.kuronami.ricetomeetyou.register.ModSounds;
import com.kuronami.ricetomeetyou.work.HandWorkSoundPhase;
import com.kuronami.ricetomeetyou.work.HandWorkStyle;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkStartInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class HandWorkSoundGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void startNotifiesAndPlaysEachTypeSound(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        List<WorkStartInfo> started = new ArrayList<>();
        List<SoundEvent> played = new ArrayList<>();
        WorkRecordManager.StartListener previous = WorkRecordManager.getStartListener();
        WorkRecordManager.setStartListener(info -> {
            started.add(info);
            played.add(WorkNetwork.playStartSound(helper.getLevel(), info));
        });
        try {
            for (HandWorkType type : HandWorkType.values()) {
                UUID worker = UUID.randomUUID();
                WorkRecordManager.start(worker, pos, GametestWorkRecipes.GRIP,
                        List.of(new ItemStack(Items.WHEAT, 1)), type);
                WorkRecordManager.discard(worker, pos);
            }
        } finally {
            WorkRecordManager.setStartListener(previous);
        }

        check(helper, started.size() == 7, "expected 7 start notifications, got " + started.size());
        check(helper, played.size() == 7, "expected 7 start sounds, got " + played.size());
        for (int index = 0; index < HandWorkType.values().length; index++) {
            HandWorkType type = HandWorkType.values()[index];
            SoundEvent expected = ModSounds.handWorkSound(type, HandWorkSoundPhase.START);
            check(helper, played.get(index) == expected,
                    "wrong start sound for " + type + ": " + HandWorkStyle.of(type).soundId(HandWorkSoundPhase.START));
        }
        check(helper, new java.util.HashSet<>(played).size() == 7, "start sounds are not unique per type");
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
