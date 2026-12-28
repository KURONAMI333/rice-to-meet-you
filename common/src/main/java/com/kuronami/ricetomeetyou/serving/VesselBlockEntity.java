package com.kuronami.ricetomeetyou.serving;

import java.util.List;

import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.work.WorkSite;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class VesselBlockEntity extends ServingVesselBlockEntity implements WorkSite {

    public VesselBlockEntity(BlockPos pos, BlockState state, VesselDefinition definition) {
        super(ModBlockEntities.VESSEL_TYPE.get(), pos, state, definition);
    }

    /**
     * 器のブロックが別の器に入れ替わった時、ブロックエンティティの削除が走らなかった残骸を
     * そのまま使わない。残骸は前の器の capacity と grid を持つため、丼に2つ目を置けないなどの
     * ずれが出る。false を返すと LevelChunk がブロックエンティティを作り直す。
     */
    public boolean isValidBlockState(BlockState state) {
        //? if >=1.21 {
        if (!super.isValidBlockState(state)) {
            return false;
        }
        //?} else {
        /*// 1.20.1 はスーパーに相当メソッドが無い。
        *///?}
        VesselDefinition definition = this.definition();
        if (definition == null) {
            // 親のコンストラクタから呼ばれる段階では、まだ definition が入っていない。
            return true;
        }
        return state.getBlock() instanceof VesselBlock vessel
                && vessel.definition().id().equals(definition.id());
    }

    public List<ItemStack> currentMaterials() {
        return this.contents().placedItems();
    }

    public boolean isWithinReach(Vec3 workerPosition, BlockPos pos) {
        return WorkSite.withinBlockReach(workerPosition, this.worldPosition);
    }

    public void finish(Quality quality) {
        if (MatchaMixing.hasIngredients(this)) {
            MatchaMixing.finish(this, quality);
        }
    }

    //? if >=1.21.11 {
    /*@Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        dropContents();
    }
    *///?}
}
