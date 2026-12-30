package com.kuronami.ricetomeetyou.device;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import java.lang.ref.WeakReference;
import java.lang.reflect.Proxy;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Fabric Transfer API における生け簀流体ストレージの droplet ↔ mB 換算（81000 = 1000 mB）および
 * 入れ子トランザクション commit 後の外側 abort ロールバックを検証する。
 */
class FabricFishTankFluidTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        //? if >=1.21.11 {
        /*var registries = net.minecraft.data.registries.VanillaRegistries.createWorldLookup();
        net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries)
                .forEach(net.minecraft.core.component.DataComponentInitializers.PendingComponents::apply);
        *///?}
    }

    private static final class TestFishTank extends FishTankBlockEntity {
        TestFishTank(BlockPos pos) {
            super(
                    //? if >=26.1 {
                    /*net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE
                            .getValue(net.minecraft.resources.Identifier.withDefaultNamespace("furnace")),
                    *///?} else {
                    BlockEntityType.FURNACE,
                    //?}
                    pos, Blocks.FURNACE.defaultBlockState());
        }
    }

    private static FluidVariant waterVariant() {
        return (FluidVariant) Proxy.newProxyInstance(
                FluidVariant.class.getClassLoader(),
                new Class<?>[]{FluidVariant.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "isBlank" -> false;
                    case "getFluid", "getObject" -> Fluids.WATER;
                    case "equals" -> args[0] == proxy;
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "toString" -> "TestWaterVariant";
                    default -> null;
                });
    }

    @Test
    void bucketDropletsConvertExactlyTo1000MbAndRejectSubMbRemainder() {
        TestFishTank tank = new TestFishTank(BlockPos.ZERO);
        Storage<FluidVariant> storage = FabricCapabilities.fishTankFluid(tank);
        FluidVariant water = waterVariant();

        // 81 droplet 未満（1 mB 未満の端数）は受け取らない
        try (Transaction tx = Transaction.openOuter()) {
            assertEquals(0L, storage.insert(water, 80L, tx));
            tx.commit();
        }
        assertEquals(0, tank.waterMb());

        // 81000 droplet（1 バケツ）でちょうど 1000 mB 入る
        try (Transaction tx = Transaction.openOuter()) {
            long inserted = storage.insert(water, FluidConstants.BUCKET, tx);
            assertEquals(81000L, inserted);
            tx.commit();
        }
        assertEquals(1000, tank.waterMb());
        assertEquals(81000L, FabricCapabilities.fishTankAmountDroplets(tank));
        assertEquals(81000L, FabricCapabilities.fishTankCapacityDroplets(tank));

        // 40500 droplet（500 mB）抽出で残り 500 mB
        try (Transaction tx = Transaction.openOuter()) {
            long extracted = storage.extract(water, 40500L, tx);
            assertEquals(40500L, extracted);
            tx.commit();
        }
        assertEquals(500, tank.waterMb());
        assertEquals(40500L, FabricCapabilities.fishTankAmountDroplets(tank));
    }

    @Test
    void nestedCommitFollowedByOuterAbortRestoresOriginalWater() {
        TestFishTank tank = new TestFishTank(BlockPos.ZERO);
        tank.setWaterMb(200);
        Storage<FluidVariant> storageA = FabricCapabilities.fishTankFluid(tank);
        Storage<FluidVariant> storageB = FabricCapabilities.fishTankFluid(tank);
        FluidVariant water = waterVariant();

        try (Transaction outer = Transaction.openOuter()) {
            try (Transaction nested1 = outer.openNested()) {
                assertEquals(24300L, storageA.insert(water, 300L * 81L, nested1));
                nested1.commit();
            }
            assertEquals(500, tank.waterMb());

            // 別インスタンスのストレージから追加挿入しても共有 SnapshotParticipant で完全に元へ戻る
            try (Transaction nested2 = outer.openNested()) {
                assertEquals(24300L, storageB.insert(water, 300L * 81L, nested2));
                nested2.commit();
            }
            assertEquals(800, tank.waterMb());

            outer.abort();
        }
        assertEquals(200, tank.waterMb());
    }

    @Test
    void snapshotMapReleasesBlockEntityAfterCommit() throws InterruptedException {
        WeakReference<TestFishTank> weakRef = populateAndCommitTransientTank();
        for (int attempt = 0; attempt < 40 && weakRef.get() != null; attempt++) {
            byte[] pressure = new byte[1024 * 1024];
            if (pressure[0] == 1) {
                break;
            }
            System.gc();
            Thread.sleep(10L);
        }
        assertNull(weakRef.get(), "FISH_TANK_SNAPSHOTS must not retain a strong reference to BlockEntity");
    }

    private static WeakReference<TestFishTank> populateAndCommitTransientTank() {
        TestFishTank tank = new TestFishTank(new BlockPos(123, 64, 456));
        Storage<FluidVariant> storage = FabricCapabilities.fishTankFluid(tank);
        FluidVariant water = waterVariant();
        try (Transaction tx = Transaction.openOuter()) {
            assertEquals(81000L, storage.insert(water, FluidConstants.BUCKET, tx));
            tx.commit();
        }
        assertEquals(1000, tank.waterMb());
        return new WeakReference<>(tank);
    }
}
