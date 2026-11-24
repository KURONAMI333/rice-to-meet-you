//? if >=1.21.11 {
/*package com.kuronami.ricetomeetyou.compat;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class AttrIds {
    private AttrIds() {
    }

    public static final Holder<Attribute> FALL_DAMAGE_MULTIPLIER = Attributes.FALL_DAMAGE_MULTIPLIER;
    public static final Holder<Attribute> EXPLOSION_KNOCKBACK_RESISTANCE = Attributes.EXPLOSION_KNOCKBACK_RESISTANCE;
    public static final Holder<Attribute> OXYGEN_BONUS = Attributes.OXYGEN_BONUS;
    public static final Holder<Attribute> SUBMERGED_MINING_SPEED = Attributes.SUBMERGED_MINING_SPEED;
}
*///?} else if >=1.21 {
package com.kuronami.ricetomeetyou.compat;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class AttrIds {
    private AttrIds() {
    }

    public static final net.minecraft.core.Holder<Attribute> FALL_DAMAGE_MULTIPLIER = Attributes.FALL_DAMAGE_MULTIPLIER;
    public static final net.minecraft.core.Holder<Attribute> EXPLOSION_KNOCKBACK_RESISTANCE = Attributes.EXPLOSION_KNOCKBACK_RESISTANCE;
    public static final net.minecraft.core.Holder<Attribute> OXYGEN_BONUS = Attributes.OXYGEN_BONUS;
    public static final net.minecraft.core.Holder<Attribute> SUBMERGED_MINING_SPEED = Attributes.SUBMERGED_MINING_SPEED;
}
//?} else {
/*package com.kuronami.ricetomeetyou.compat;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class AttrIds {
    private AttrIds() {
    }

    public static final Attribute FALL_DAMAGE_MULTIPLIER = Attributes.KNOCKBACK_RESISTANCE;
    public static final Attribute EXPLOSION_KNOCKBACK_RESISTANCE = Attributes.KNOCKBACK_RESISTANCE;
    public static final Attribute OXYGEN_BONUS = Attributes.MAX_HEALTH;
    public static final Attribute SUBMERGED_MINING_SPEED = Attributes.ATTACK_SPEED;
}
*///?}
