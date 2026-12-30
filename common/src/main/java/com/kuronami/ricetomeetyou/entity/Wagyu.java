package com.kuronami.ricetomeetyou.entity;

import com.kuronami.ricetomeetyou.register.ModEntities;

//? if >=1.21.11 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.cow.CowVariants;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;
*///?} else {
import net.minecraft.world.entity.animal.Cow;
//?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Wagyu extends Cow {

    public Wagyu(EntityType<? extends Wagyu> type, Level level) {
        super(type, level);
    }

    //? if >=1.21.11 {
    /*@Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            EntitySpawnReason spawnReason, @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
        level.registryAccess().lookup(Registries.COW_VARIANT)
                .flatMap(registry -> registry.get(CowVariants.TEMPERATE))
                .ifPresent(this::setVariant);
        return result;
    }
    *///?}

    public Wagyu getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        //? if >=1.21.11 {
        /*return ModEntities.WAGYU.get().create(level, EntitySpawnReason.BREEDING);
        *///?} else {
        return ModEntities.WAGYU.get().create(level);
        //?}
    }
}
