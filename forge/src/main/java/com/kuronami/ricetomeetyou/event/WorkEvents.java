package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerEvent;

@Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID)
public final class WorkEvents {

    private WorkEvents() {
    }

    @SubscribeEvent
    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        WorkRecordManager.onDisconnect(event.getEntity().getUUID());
        // 先付の「次の1回」はログアウトで消す（別のワールドへ持ち越さない）。死亡では消さない（料理の効果も死亡をまたいで戻すのと揃える）。
        com.kuronami.ricetomeetyou.effect.SakizukeState.clear(event.getEntity().getUUID());
        com.kuronami.ricetomeetyou.effect.ShitatsuzumiCooldown.clear(event.getEntity().getUUID());
    }
}
