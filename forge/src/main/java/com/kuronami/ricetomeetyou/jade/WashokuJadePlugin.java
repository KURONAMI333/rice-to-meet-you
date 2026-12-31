package com.kuronami.ricetomeetyou.jade;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceBlock;
import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.furniture.ZatakuBlock;
import com.kuronami.ricetomeetyou.gather.FishTankBlock;
import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import com.kuronami.ricetomeetyou.gather.IsoTubBlock;
import com.kuronami.ricetomeetyou.gather.IsoTubBlockEntity;
import com.kuronami.ricetomeetyou.gather.TrapBlock;
import com.kuronami.ricetomeetyou.gather.TrapBlockEntity;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.serving.VesselBlock;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.storage.FoodContainerBlock;
import com.kuronami.ricetomeetyou.storage.FoodContainerBlockEntity;

import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Jade が入っている時だけ読み込まれる。器具と保管の中身・状態をサーバー側の値から出す。 */
@WailaPlugin(RiceToMeetYou.MODID)
public final class WashokuJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(new JadeDataProvider(DeviceJadeProvider.INSTANCE), DeviceBlockEntity.class);
        registration.registerBlockDataProvider(new JadeDataProvider(TrapJadeProvider.INSTANCE), TrapBlockEntity.class);
        registration.registerBlockDataProvider(new JadeDataProvider(IsoTubJadeProvider.INSTANCE), IsoTubBlockEntity.class);
        registration.registerBlockDataProvider(new JadeDataProvider(FishTankJadeProvider.INSTANCE), FishTankBlockEntity.class);
        registration.registerBlockDataProvider(new JadeDataProvider(FoodContainerJadeProvider.INSTANCE), FoodContainerBlockEntity.class);
        registration.registerBlockDataProvider(new JadeDataProvider(VesselJadeProvider.INSTANCE), VesselBlockEntity.class);
        registration.registerBlockDataProvider(new JadeDataProvider(PrepTableJadeProvider.INSTANCE), PrepTableBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(DeviceJadeProvider.INSTANCE, DeviceBlock.class);
        registration.registerBlockComponent(TrapJadeProvider.INSTANCE, TrapBlock.class);
        registration.registerBlockComponent(IsoTubJadeProvider.INSTANCE, IsoTubBlock.class);
        registration.registerBlockComponent(FishTankJadeProvider.INSTANCE, FishTankBlock.class);
        registration.registerBlockComponent(FoodContainerJadeProvider.INSTANCE, FoodContainerBlock.class);
        registration.registerBlockComponent(VesselJadeProvider.INSTANCE, VesselBlock.class);
        registration.registerBlockComponent(PrepTableJadeProvider.INSTANCE, PrepTableBlock.class);
        registration.registerBlockComponent(ZatakuJadeProvider.INSTANCE, ZatakuBlock.class);
    }
}
