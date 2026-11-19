package com.kuronami.ricetomeetyou.slice;

public final class SliceRegistration {

    private static boolean registered;

    private SliceRegistration() {
    }

    public static synchronized void register() {
        if (registered) {
            return;
        }
        registered = true;
        SliceItems.PUFFERFISH_NIGIRI.getId();
        SliceItems.BROKEN_PUFFERFISH_NIGIRI.getId();
    }
}
