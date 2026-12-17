package com.kuronami.ricetomeetyou.device;

public final class DeviceLoopHook {

    @FunctionalInterface
    public interface Hook {
        void accept(DeviceBlockEntity device);
    }

    private static Hook clientTick = device -> {
    };
    private static Hook removed = device -> {
    };

    private DeviceLoopHook() {
    }

    public static void setClientTick(Hook hook) {
        clientTick = hook == null ? device -> {
        } : hook;
    }

    public static void setRemoved(Hook hook) {
        removed = hook == null ? device -> {
        } : hook;
    }

    public static void onClientTick(DeviceBlockEntity device) {
        clientTick.accept(device);
    }

    public static void onRemoved(DeviceBlockEntity device) {
        removed.accept(device);
    }
}
