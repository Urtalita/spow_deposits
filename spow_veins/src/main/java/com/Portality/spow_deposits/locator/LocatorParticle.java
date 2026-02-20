package com.Portality.spow_deposits.locator;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.Nullable;

public class LocatorParticle extends TextureSheetParticle {
    protected LocatorParticle(ClientLevel pLevel, double pX, double pY, double pZ,
                                   SpriteSet spriteSet, double pXSpeed, double pYSpeed, double pZSpeed) {
            super(pLevel, pX, pY, pZ, pXSpeed, 0, pZSpeed);

            this.friction = 0f;
            this.lifetime = 100;

            this.setSpriteFromAge(spriteSet);

            this.rCol = 1f;
            this.gCol = 1f;
            this.bCol = 1f;

            this.scale((float) pYSpeed);
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }

        public static class Provider implements ParticleProvider<SimpleParticleType> {
            private final SpriteSet spriteSet;

            public Provider(SpriteSet spriteSet) {
                this.spriteSet = spriteSet;
            }

            @Nullable
            @Override
            public Particle createParticle(SimpleParticleType pType, ClientLevel pLevel, double pX, double pY, double pZ,
                                           double pXSpeed, double pYSpeed, double pZSpeed) {
                return new LocatorParticle(pLevel, pX, pY, pZ, this.spriteSet, pXSpeed, pYSpeed, pZSpeed);
            }
        }
}
