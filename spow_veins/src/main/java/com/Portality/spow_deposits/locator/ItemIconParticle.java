package com.Portality.spow_deposits.locator;

import com.Portality.spow_deposits.OreTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

public class ItemIconParticle extends TextureSheetParticle {
    protected ItemIconParticle(ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed) {
            super(pLevel, pX, pY, pZ, pXSpeed, 0, pZSpeed);

            Block block = OreTypes.values()[(int) pXSpeed].fullBlock;

            this.friction = 0f;
            this.lifetime = 100;

            if(block == Blocks.LAVA){
                this.setSprite(Minecraft.getInstance().getItemRenderer().getModel(new ItemStack(Items.LAVA_BUCKET), level, null, 0).getParticleIcon());
            } else {
                this.setSprite(Minecraft.getInstance().getItemRenderer().getModel(new ItemStack(block), level, null, 0).getParticleIcon());
            }

            this.rCol = 1f;
            this.gCol = 1f;
            this.bCol = 1f;

            this.scale((float) pYSpeed);
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.TERRAIN_SHEET;
        }

        public static class Provider implements ParticleProvider<SimpleParticleType> {

            public Provider(SpriteSet spriteSet) {}

            @Nullable
            @Override
            public Particle createParticle(SimpleParticleType pType, ClientLevel pLevel, double pX, double pY, double pZ,
                                           double pXSpeed, double pYSpeed, double pZSpeed) {
                return new ItemIconParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed);
            }
        }
}
