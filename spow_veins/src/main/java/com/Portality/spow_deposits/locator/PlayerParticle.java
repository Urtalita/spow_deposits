package com.Portality.spow_deposits.locator;

import com.Portality.spow_deposits.Spow_deposits;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Map;

public class PlayerParticle extends TextureSheetParticle {
    private ResourceLocation playerSkin = null;

    protected PlayerParticle(ClientLevel pLevel, double pX, double pY, double pZ,
                             double playerX, double pYSpeed, double playerZ) {
        super(pLevel, pX, pY, pZ, 0, 0, 0);

        this.friction = 0f;
        this.lifetime = 100;

        this.rCol = 1f;
        this.gCol = 1f;
        this.bCol = 1f;

        this.scale((float) pYSpeed);

        this.setSprite(Minecraft.getInstance().getItemRenderer().getModel(new ItemStack(Spow_deposits.LOCATOR.get()), level, null, 0).getParticleIcon());

        int entityId = (int) playerX;
        com.mojang.authlib.GameProfile profile = null;

        Entity entity = level.getEntity(entityId);
        if (entity instanceof Player player) {
            profile = player.getGameProfile();
        } else {
            var connection = Minecraft.getInstance().getConnection();
            if (connection != null) {
                for (var info : connection.getOnlinePlayers()) {
                    if (info.getProfile() != null) {
                        profile = info.getProfile();
                    }
                }
            }
        }

        if(profile != null){
            playerSkin = Minecraft.getInstance().getSkinManager().m_240306_(profile);
        }
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float pPartialTicks) {
        if (playerSkin == null) return;

        VertexConsumer playerBuffer = Minecraft.getInstance().renderBuffers().bufferSource()
                .getBuffer(RenderType.entityTranslucent(playerSkin));
        var bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();

        Vec3 vec3 = camera.getPosition();
        float f = (float)(Mth.lerp((double)pPartialTicks, this.xo, this.x) - vec3.x());
        float f1 = (float)(Mth.lerp((double)pPartialTicks, this.yo, this.y) - vec3.y());
        float f2 = (float)(Mth.lerp((double)pPartialTicks, this.zo, this.z) - vec3.z());
        Quaternionf quaternionf;
        if (this.roll == 0.0F) {
            quaternionf = camera.rotation();
        } else {
            quaternionf = new Quaternionf(camera.rotation());
            quaternionf.rotateZ(Mth.lerp(pPartialTicks, this.oRoll, this.roll));
        }

        Vector3f[] avector3f = new Vector3f[]{new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)};
        float f3 = this.getQuadSize(pPartialTicks);

        for(int i = 0; i < 4; ++i) {
            Vector3f vector3f = avector3f[i];
            vector3f.rotate(quaternionf);
            vector3f.mul(f3);
            vector3f.add(f, f1, f2);
        }

        float u0 = 0.125f; // min X лица
        float v0 = 0.125f; // min Y лица
        float u1 = 0.25f;  // max X лица
        float v1 = 0.25f;  // max Y лица

        int j = this.getLightColor(pPartialTicks);

        // Отрисовка вершин (проверьте порядок UV, чтобы лицо не было перевернуто)
        playerBuffer.vertex(avector3f[0].x(), avector3f[0].y(), avector3f[0].z())
                .color(this.rCol, this.gCol, this.bCol, this.alpha)
                .uv(u1, v1)
                .overlayCoords(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                .uv2(j)
                .normal(0, 1, 0) // Добавлено!
                .endVertex();

        playerBuffer.vertex(avector3f[1].x(), avector3f[1].y(), avector3f[1].z())
                .color(this.rCol, this.gCol, this.bCol, this.alpha)
                .uv(u1, v0)
                .overlayCoords(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                .uv2(j)
                .normal(0, 1, 0) // Добавлено!
                .endVertex();

        playerBuffer.vertex(avector3f[2].x(), avector3f[2].y(), avector3f[2].z())
                .color(this.rCol, this.gCol, this.bCol, this.alpha)
                .uv(u0, v0)
                .overlayCoords(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                .uv2(j)
                .normal(0, 1, 0) // Добавлено!
                .endVertex();

        playerBuffer.vertex(avector3f[3].x(), avector3f[3].y(), avector3f[3].z())
                .color(this.rCol, this.gCol, this.bCol, this.alpha)
                .uv(u0, v1)
                .overlayCoords(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                .uv2(j)
                .normal(0, 1, 0) // Добавлено!
                .endVertex();

        bufferSource.endBatch(RenderType.entityTranslucent(playerSkin));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {

        public Provider(SpriteSet spriteSet) {}

        @Nullable
        @Override
        public Particle createParticle(SimpleParticleType pType, ClientLevel pLevel, double pX, double pY, double pZ,
                                       double pXSpeed, double pYSpeed, double pZSpeed) {
            return new PlayerParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed);
        }
    }
}
