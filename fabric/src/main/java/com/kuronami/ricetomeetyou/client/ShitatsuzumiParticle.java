package com.kuronami.ricetomeetyou.client;

import net.minecraft.client.multiplayer.ClientLevel;
//? if >=1.21.11 {
/*import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
*///?} else {
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
//?}

public final class ShitatsuzumiParticle
        //? if >=1.21.11 {
        /*extends SingleQuadParticle {
        *///?} else {
        extends TextureSheetParticle {
        //?}

    //? if >=1.21.11 {
    /*ShitatsuzumiParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz,
            SpriteSet sprites) {
        super(level, x, y, z, dx, dy, dz, sprites.first());
        this.lifetime = 24;
        this.gravity = 0.02F;
        this.quadSize = 0.18F;
        this.rCol = 1.0F;
        this.gCol = 0.85F;
        this.bCol = 0.30F;
        this.setSpriteFromAge(sprites);
    }

    @Override
    protected Layer getLayer() {
        return Layer.OPAQUE;
    }
    *///?} else {
    ShitatsuzumiParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
        super(level, x, y, z, dx, dy, dz);
        this.lifetime = 24;
        this.gravity = 0.02F;
        this.quadSize = 0.18F;
        this.rCol = 1.0F;
        this.gCol = 0.85F;
        this.bCol = 0.30F;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
    //?}
}
