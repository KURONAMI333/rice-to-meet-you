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
    public static void fishBoxLaysTwoFishAndStacksTheThird(GameTestHelper helper) {
        // 魚は z 方向へ縦に寝かせる（Y 0/180度）。下の2匹は x 5/16 と 11/16（幅 6 で内側 2..14 に収まる）、
        // 3匹目は中央 x 8/16 で 2/16 上に重ねる。段4も3匹まで
        StorageRenderMath.CellPlacement first = StorageRenderMath.cellPlacement(StorageKind.FISH_BOX, 0, 4);
        near(helper, 5.0D / 16.0D, first.x(), "fish 0 x");
        near(helper, 3.0D / 16.0D, first.y(), "fish 0 y");
        near(helper, 8.0D / 16.0D, first.z(), "fish 0 z");
        near(helper, 0.0D, first.yawDeg(), "fish 0 yaw");
        StorageRenderMath.CellPlacement second = StorageRenderMath.cellPlacement(StorageKind.FISH_BOX, 1, 4);
        near(helper, 11.0D / 16.0D, second.x(), "fish 1 x");
        near(helper, 3.0D / 16.0D, second.y(), "fish 1 y");
        near(helper, 180.0D, second.yawDeg(), "fish 1 yaw");
        StorageRenderMath.CellPlacement third = StorageRenderMath.cellPlacement(StorageKind.FISH_BOX, 2, 3);
        near(helper, 8.0D / 16.0D, third.x(), "fish 2 x");
        near(helper, 5.0D / 16.0D, third.y(), "fish 2 y");
        StorageRenderMath.CellPlacement alone = StorageRenderMath.cellPlacement(StorageKind.FISH_BOX, 0, 1);
        near(helper, 8.0D / 16.0D, alone.x(), "fish alone x");
        near(helper, 8.0D / 16.0D, alone.z(), "fish alone z");
        int[] expectedCount = {1, 2, 3, 3};
        for (int stage = 1; stage <= 4; stage++) {
            int count = StorageRenderMath.visibleCount(StorageKind.FISH_BOX, stage);
            if (count != expectedCount[stage - 1]) {
                helper.fail("fish box stage " + stage + " draws " + count);
            }
        }
        if (StorageRenderMath.visibleCount(StorageKind.BASKET, 4) != 4) {
            helper.fail("basket must draw every stage");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishBoxSpritesStackTheThirdInFront(GameTestHelper helper) {
        // 立体の無い魚（鮭・フグ）の平たい絵も下に2匹、3匹目は上げて手前（z が大きい）に出す
        StorageRenderMath.CellPlacement first = StorageRenderMath.spritePlacement(StorageKind.FISH_BOX, 0, 4);
        StorageRenderMath.CellPlacement second = StorageRenderMath.spritePlacement(StorageKind.FISH_BOX, 1, 4);
        StorageRenderMath.CellPlacement third = StorageRenderMath.spritePlacement(StorageKind.FISH_BOX, 2, 4);
        near(helper, 5.0D / 16.0D, first.x(), "sprite 0 x");
        near(helper, 11.0D / 16.0D, second.x(), "sprite 1 x");
        near(helper, 0.0D, first.y(), "sprite 0 rise");
        near(helper, 8.0D / 16.0D, third.x(), "sprite 2 x");
        near(helper, 2.5D / 16.0D, third.y(), "sprite 2 rise");
        if (!(third.z() > first.z())) {
            helper.fail("third sprite must sit in front of the bottom pair");
        }
        near(helper, 8.0D / 16.0D, StorageRenderMath.spritePlacement(StorageKind.FISH_BOX, 0, 1).x(),
                "sprite alone x");
        if (StorageRenderMath.spritePlacement(StorageKind.BASKET, 0, 4) != null) {
            helper.fail("basket sprites keep the plain cell layout");
        }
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
