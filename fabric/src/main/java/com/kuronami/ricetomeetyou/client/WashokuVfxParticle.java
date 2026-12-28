package com.kuronami.ricetomeetyou.client;

import net.minecraft.client.multiplayer.ClientLevel;
//? if >=1.21.11 {
/*import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
*///?} else {
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
//?}

/**
 * 6 フレーム構成のカスタムドット絵パーティクル。種別ごとに自然な寿命・重力・揺らぎを与える。
 */
public final class WashokuVfxParticle
        //? if >=1.21.11 {
        /*extends SingleQuadParticle {
        *///?} else {
        extends TextureSheetParticle {
        //?}

    public enum Style {
        OIL_SPARK(10, 6, 0.24F, 0.09F, 0.03F, false),
        EMBER(16, 12, -0.02F, 0.09F, 0.04F, true),
        FLOUR_DUST(22, 12, 0.02F, 0.12F, 0.05F, true),
        ICE_FLAKE(14, 8, 0.16F, 0.09F, 0.04F, true),
        SIMMER_BUBBLE(14, 8, -0.03F, 0.10F, 0.04F, false),
        SUPERB_GLINT(18, 8, -0.01F, 0.11F, 0.04F, true),
        LIPSMACK_SPARK(20, 8, -0.015F, 0.12F, 0.04F, true);

        final int baseLife;
        final int lifeRange;
        final float gravity;
        final float baseSize;
        final float sizeRange;
        final boolean gentleSway;

        Style(int baseLife, int lifeRange, float gravity, float baseSize, float sizeRange, boolean gentleSway) {
            this.baseLife = baseLife;
            this.lifeRange = lifeRange;
            this.gravity = gravity;
            this.baseSize = baseSize;
            this.sizeRange = sizeRange;
            this.gentleSway = gentleSway;
        }
    }

    private final SpriteSet sprites;
    private final Style style;
    private final double phase;

    WashokuVfxParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz,
            SpriteSet sprites, Style style) {
        //? if >=1.21.11 {
        /*super(level, x, y, z, dx, dy, dz, sprites.first());
        *///?} else {
        super(level, x, y, z, dx, dy, dz);
        //?}
        this.sprites = sprites;
        this.style = style;
        this.phase = this.random.nextDouble() * Math.PI * 2.0D;
        this.lifetime = style.baseLife + this.random.nextInt(style.lifeRange);
        this.gravity = style.gravity;
        this.quadSize = style.baseSize + this.random.nextFloat() * style.sizeRange;
        this.xd = dx;
        this.yd = dy;
        this.zd = dz;
        this.alpha = 1.0F;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.style.gentleSway) {
            this.xd += Math.sin(this.age * 0.25D + this.phase) * 0.0012D;
            this.zd += Math.cos(this.age * 0.22D + this.phase) * 0.0012D;
        }
        this.setSpriteFromAge(this.sprites);
        float life = (float) this.age / (float) Math.max(1, this.lifetime);
        this.alpha = life <= 0.7F ? 1.0F : Math.max(0.0F, 1.0F - (life - 0.7F) / 0.3F);
    }

    //? if >=1.21.11 {
    /*@Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }
    *///?} else {
    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
    //?}
}
