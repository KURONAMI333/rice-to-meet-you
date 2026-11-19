package com.kuronami.ricetomeetyou.work;

public enum HandWorkType {
    GRIP("grip"),
    CUT("cut"),
    TURN("turn"),
    LIFT("lift"),
    MIX("mix"),
    SPIN("spin"),
    POUND("pound");

    private final String id;

    HandWorkType(String id) {
        this.id = id;
    }

    public String id() {
        return this.id;
    }

    public String motionKey() {
        return "handwork." + this.id + ".motion";
    }

    public String soundKey() {
        return "handwork." + this.id + ".sound";
    }

    public String poorModelKey() {
        return "handwork." + this.id + ".poor";
    }
}
