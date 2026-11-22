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

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void basketPutsTwoItemsInEachCell(GameTestHelper helper) {
        // 段4は2升。1升目は x=4/16、2升目は x=12/16、z は中央 8/16
        StorageRenderMath.CellPlacement first = StorageRenderMath.cellPlacement(StorageKind.BASKET, 0, 4);
        near(helper, 4.0D / 16.0D, first.x(), "basket first x");
        near(helper, 4.0D / 16.0D, first.y(), "basket first y");
        near(helper, 8.0D / 16.0D, first.z(), "basket first z");
        near(helper, 0.0D, first.yawDeg(), "basket first yaw");

        StorageRenderMath.CellPlacement second = StorageRenderMath.cellPlacement(StorageKind.BASKET, 1, 4);
        near(helper, 4.75D / 16.0D, second.x(), "basket second x");
        near(helper, 5.0D / 16.0D, second.y(), "basket second y");
        near(helper, 8.0D / 16.0D, second.z(), "basket second z");
        near(helper, 90.0D, second.yawDeg(), "basket second yaw");

        StorageRenderMath.CellPlacement third = StorageRenderMath.cellPlacement(StorageKind.BASKET, 2, 4);
        near(helper, 12.0D / 16.0D, third.x(), "basket third x");
        near(helper, 12.75D / 16.0D,
                StorageRenderMath.cellPlacement(StorageKind.BASKET, 3, 4).x(), "basket fourth x");

        // 段1〜2は1升に寄せる。2個目は升目の中央から 0.75/16 横へずらす
        near(helper, 8.0D / 16.0D, StorageRenderMath.cellPlacement(StorageKind.BASKET, 0, 1).x(),
                "basket stage 1 x");
        near(helper, 8.75D / 16.0D, StorageRenderMath.cellPlacement(StorageKind.BASKET, 1, 2).x(),
                "basket stage 2 x");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishBoxLinesTheFishUpAlongZ(GameTestHelper helper) {
        // 段4は z 方向に4匹。x は中央 8/16、魚は横向き（Y 90度）
        double[] expectedZ = {4.0D / 16.0D, 20.0D / 48.0D, 28.0D / 48.0D, 12.0D / 16.0D};
        for (int i = 0; i < 4; i++) {
            StorageRenderMath.CellPlacement at = StorageRenderMath.cellPlacement(StorageKind.FISH_BOX, i, 4);
            near(helper, 8.0D / 16.0D, at.x(), "fish " + i + " x");
            near(helper, 3.0D / 16.0D, at.y(), "fish " + i + " y");
            near(helper, expectedZ[i], at.z(), "fish " + i + " z");
            near(helper, 90.0D, at.yawDeg(), "fish " + i + " yaw");
        }
        near(helper, 8.0D / 16.0D, StorageRenderMath.cellPlacement(StorageKind.FISH_BOX, 0, 1).z(),
                "fish alone z");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void otherKindsKeepTheirOldCellLayout(GameTestHelper helper) {
        for (StorageKind kind : StorageKind.values()) {
            if (kind == StorageKind.BASKET || kind == StorageKind.FISH_BOX) {
                continue;
            }
            for (int index = 0; index < kind.stageCount(); index++) {
                if (StorageRenderMath.cellPlacement(kind, index, kind.stageCount()) != null) {
                    helper.fail(kind.path() + " must keep the plain cell layout");
                }
            }
        }
        if (StorageRenderMath.cellPlacement(null, 0, 1) != null) {
            helper.fail("null kind must not produce a placement");
        }
        helper.succeed();
    }

    private static void near(GameTestHelper helper, double expected, double actual, String label) {
        if (Math.abs(expected - actual) > 1.0E-6D) {
            helper.fail(label + " is " + actual + ", expected " + expected);
        }
    }
}
