package com.kuronami.ricetomeetyou.jade;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

/** 26.3 の Jade は data provider と component provider の兼用を拒否する。 */
final class JadeDataProvider implements IServerDataProvider<BlockAccessor> {

    private final IServerDataProvider<BlockAccessor> delegate;

    JadeDataProvider(IServerDataProvider<BlockAccessor> delegate) {
        this.delegate = delegate;
    }

    @Override
    //? if >=1.21.11 {
    /* public Identifier getUid() {
    *///?} else {
    public ResourceLocation getUid() {
    //?}
        return this.delegate.getUid();
    }

    @Override
    public int getDefaultPriority() {
        return this.delegate.getDefaultPriority();
    }

    @Override
    public void appendServerData(net.minecraft.nbt.CompoundTag data, BlockAccessor accessor) {
        this.delegate.appendServerData(data, accessor);
    }
}
