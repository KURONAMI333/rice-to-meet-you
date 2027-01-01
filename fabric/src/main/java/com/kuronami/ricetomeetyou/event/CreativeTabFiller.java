package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.BuildCreativeModeTabContentsEvent;

public final class CreativeTabFiller {

    private CreativeTabFiller() {
    }

    public static void buildContents(BuildCreativeModeTabContentsEvent event) {
        // KURA-035: バニラクリエイティブタブへの混入は行わず、独自3タブへ集約する。
    }
}
