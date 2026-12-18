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
 * 炊きたて・出来立ての白い湯気。焚き火の煙ではなく、細く柔らかく立ち上る湯気にする。
 * 12フレームを寿命に合わせて再生し、横へはわずかに揺らぎながら上昇して、最後はふんわり消える。
 */
public final class WashokuSteamParticle
        //? if >=1.21.11 {
        /*extends SingleQuadParticle {
        *///?} else {
        extends TextureSheetParticle {
        //?}

    private static final float MAX_ALPHA = 0.6F;

    private final SpriteSet sprites;
    private final double phase;

    WashokuSteamParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz,
            SpriteSet sprites) {
        //? if >=1.21.11 {
        /*super(level, x, y, z, dx, dy, dz, sprites.first());
        *///?} else {
        super(level, x, y, z, dx, dy, dz);
        //?}
        this.sprites = sprites;
        this.phase = this.random.nextDouble() * Math.PI * 2.0D;
        this.lifetime = 65 + this.random.nextInt(45);
        // 重力はほぼ効かせず、浮力だけで緩やかに上がる。Particle.tick は 0.04 * gravity を引く。
        this.gravity = 3.0E-6F;
        this.quadSize = 0.16F + this.random.nextFloat() * 0.08F;
        // コンストラクタが速度に乱数を足すので、ここで意図した上昇速度へ戻す。
        this.xd = 0.0D;
        this.yd = 0.008D + this.random.nextDouble() * 0.008D;
        this.zd = 0.0D;
        this.alpha = MAX_ALPHA;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        this.xd = Math.sin(this.age * 0.06D + this.phase) * 0.0025D;
        this.zd = Math.cos(this.age * 0.05D + this.phase) * 0.0025D;
        this.setSpriteFromAge(this.sprites);
        float life = (float) this.age / (float) this.lifetime;
        this.alpha = life <= 0.7F ? MAX_ALPHA : MAX_ALPHA * (1.0F - (life - 0.7F) / 0.3F);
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
