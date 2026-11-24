package com.kuronami.ricetomeetyou.entity;

import com.kuronami.ricetomeetyou.register.ModEntities;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.EntitySpawnReason;
*///?}
//? if >=1.21.11 {
/* import net.minecraft.world.entity.animal.cow.Cow;
*///?} else {
import net.minecraft.world.entity.animal.Cow;
//?}
import net.minecraft.world.level.Level;

public class Wagyu extends Cow {

    public Wagyu(EntityType<? extends Wagyu> type, Level level) {
        super(type, level);
    }

    @Override
    public Wagyu getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        //? if >=1.21.11 {
        /*return ModEntities.WAGYU.get().create(level, EntitySpawnReason.BREEDING);
        *///?} else {
        return ModEntities.WAGYU.get().create(level);
        //?}
    }
}
