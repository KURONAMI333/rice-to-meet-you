package com.kuronami.ricetomeetyou.gather;

/** 磯メガネ＋磯着の空気上限拡張状態を Entity に保持するための内部フック。 */
public interface DiveGearAirState {

    boolean riceToMeetYou$wasDiveGearBoosted();

    void riceToMeetYou$setDiveGearBoosted(boolean boosted);
}
