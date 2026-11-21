package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.client.PlacedModels;
import com.kuronami.ricetomeetyou.client.StorageRenderMath;
import com.kuronami.ricetomeetyou.storage.StorageKind;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class StorageRenderMathGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void storageModelIdUsesKindFolder(GameTestHelper helper) {
        check(helper, StorageKind.FISH_BOX, "minecraft:salmon", "minecraft:placed/storage/fish_box/salmon");
        check(helper, StorageKind.BASKET, "minecraft:carrot", "minecraft:placed/storage/basket/carrot");
        check(helper, StorageKind.RICE_BIN, "minecraft:wheat", "minecraft:placed/storage/rice_bin/wheat");
        check(helper, StorageKind.JAR, "rice_to_meet_you:sake", "rice_to_meet_you:placed/storage/jar/sake");
        check(helper, StorageKind.HANGING, "minecraft:dried_kelp",
                "minecraft:placed/storage/hanging/dried_kelp");
        if (StorageRenderMath.storageModelId(null, ResourceLocation.parse("minecraft:salmon")) != null) {
            helper.fail("null kind must not produce a storage model id");
        }
        if (StorageRenderMath.storageModelId(StorageKind.FISH_BOX, null) != null) {
            helper.fail("null item must not produce a storage model id");
        }
        helper.succeed();
    }

    /** 描く側が引く id と、models/placed 以下を登録する時に付く id が一致すること。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void storageModelIdMatchesRegisteredFile(GameTestHelper helper) {
        ResourceLocation fileId = PlacedModels.modelIdForFile(ResourceLocation.fromNamespaceAndPath(
                "minecraft", "models/placed/storage/fish_box/salmon.json"));
        ResourceLocation expected = ResourceLocation.fromNamespaceAndPath(
                "minecraft", "placed/storage/fish_box/salmon");
        if (!expected.equals(fileId)) {
            helper.fail("file registered as " + fileId + ", expected " + expected);
        }
        ResourceLocation looked = StorageRenderMath.storageModelId(
                StorageKind.FISH_BOX, ResourceLocation.parse("minecraft:salmon"));
        if (!expected.equals(looked)) {
            helper.fail("renderer looks up " + looked + ", registered as " + expected);
        }
        // PlacedModels.bakedAt は完成した id を受けるので、baked(item) が付ける placed/ と二重にならない
        if (!looked.equals(PlacedModels.modelId("minecraft:storage/fish_box/salmon"))) {
            helper.fail("baked(item) path is " + PlacedModels.modelId("minecraft:storage/fish_box/salmon")
                    + ", expected " + looked);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fillOffsetLowersRiceBinAndJarByStage(GameTestHelper helper) {
        // 満杯（段4）は下げず、段が下がるほど満杯のモデルを沈める
        near(helper, 0.0D, StorageRenderMath.fillOffsetY(StorageKind.RICE_BIN, 4), "rice_bin stage 4");
        near(helper, -2.5D / 16.0D, StorageRenderMath.fillOffsetY(StorageKind.RICE_BIN, 3), "rice_bin stage 3");
        near(helper, -5.0D / 16.0D, StorageRenderMath.fillOffsetY(StorageKind.RICE_BIN, 2), "rice_bin stage 2");
        near(helper, -7.5D / 16.0D, StorageRenderMath.fillOffsetY(StorageKind.RICE_BIN, 1), "rice_bin stage 1");
        near(helper, 0.0D, StorageRenderMath.fillOffsetY(StorageKind.JAR, 4), "jar stage 4");
        near(helper, -7.5D / 16.0D, StorageRenderMath.fillOffsetY(StorageKind.JAR, 1), "jar stage 1");
        near(helper, 10.0D / 16.0D, StorageRenderMath.fillDepth(StorageKind.RICE_BIN), "rice_bin depth");
        near(helper, 10.0D / 16.0D, StorageRenderMath.fillDepth(StorageKind.JAR), "jar depth");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fillOffsetStaysZeroForShallowKinds(GameTestHelper helper) {
        for (StorageKind kind : StorageKind.values()) {
            boolean deep = kind == StorageKind.RICE_BIN || kind == StorageKind.JAR;
            if (deep) {
                continue;
            }
            for (int stage = 0; stage <= kind.stageCount() + 1; stage++) {
                near(helper, 0.0D, StorageRenderMath.fillOffsetY(kind, stage),
                        kind.path() + " stage " + stage);
            }
            near(helper, 0.0D, StorageRenderMath.fillDepth(kind), kind.path() + " depth");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fillOffsetClampsStageToRange(GameTestHelper helper) {
        // 段0は空なので描かれないが、渡されても段1と同じ沈み方に収める
        near(helper, StorageRenderMath.fillOffsetY(StorageKind.JAR, 1),
                StorageRenderMath.fillOffsetY(StorageKind.JAR, 0), "jar stage 0");
        near(helper, 0.0D, StorageRenderMath.fillOffsetY(StorageKind.JAR, 9), "jar stage 9");
        near(helper, 0.0D, StorageRenderMath.fillOffsetY(StorageKind.RICE_BIN, 99), "rice_bin stage 99");
        helper.succeed();
    }

    private static void check(GameTestHelper helper, StorageKind kind, String item, String expected) {
        ResourceLocation actual = StorageRenderMath.storageModelId(kind, ResourceLocation.parse(item));
        ResourceLocation wanted = ResourceLocation.parse(expected);
        if (!wanted.equals(actual)) {
            helper.fail(item + " in " + kind.path() + " is " + actual + ", expected " + wanted);
        }
    }

    private static void near(GameTestHelper helper, double expected, double actual, String label) {
        if (Math.abs(expected - actual) > 1.0E-6D) {
            helper.fail(label + " is " + actual + ", expected " + expected);
        }
    }
}
