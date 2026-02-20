package com.Portality.spow_deposits.locator;

import com.Portality.spow_deposits.OreTypes;
import com.Portality.spow_deposits.Spow_deposits;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.HashMap;
import java.util.List;
import java.util.function.Supplier;
import java.util.logging.Level;

public class LocatorToServerPacket {
    int searchRadius;

    public LocatorToServerPacket(int searchRadius) {
        this.searchRadius = searchRadius;
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        contextSupplier.get().enqueueWork(() -> {
            ServerPlayer player = contextSupplier.get().getSender();
            ServerLevel level = contextSupplier.get().getSender().serverLevel();

            MutableComponent component = Component.literal("Search radius: " + searchRadius * 16 + " blocks ");

            if(searchRadius == 8){
                component.append("(lowered bc it's raining)");
                component.withStyle(ChatFormatting.YELLOW);

                player.sendSystemMessage(component, true);
            }
            if(searchRadius == 7){
                component.append("(lowered bc it's thunder)");
                component.withStyle(ChatFormatting.YELLOW);

                player.sendSystemMessage(component, true);
            }
            if (searchRadius == 6) {
                component.append("(lowered bc you are in the ocean)");
                component.withStyle(ChatFormatting.YELLOW);

                player.sendSystemMessage(component, true);
            }

            if(player != null && level != null){
                Vec3 eyePos = player.getEyePosition();

                HashMap<ChunkPos, OreTypes> found = DepositStorage.locate(contextSupplier.get().getSender().serverLevel(), contextSupplier.get().getSender().getOnPos(), searchRadius);
                for(ChunkPos type : found.keySet()){
                    //contextSupplier.get().getSender().sendSystemMessage(Component.literal("found: " + found.get(type) + " at: "
                    //        + type.getMiddleBlockPosition(100).getX() + " " + type.getMiddleBlockPosition(100).getZ()));


                    ChunkPos chunkPos = type;
                    OreTypes oreType = found.get(type);

                    // Координаты центра чанка на уровне глаз игрока (для горизонтального направления)
                    double targetX = (chunkPos.x << 4) + 8;   // центральный блок по X
                    double targetZ = (chunkPos.z << 4) + 8;   // центральный блок по Z
                    Vec3 targetPos = new Vec3(targetX, eyePos.y, targetZ);

                    // Вектор от игрока к центру чанка
                    Vec3 toTarget = targetPos.subtract(eyePos);
                    if (toTarget.lengthSqr() <= 40 * oreType.sizeMultiplayer){
                        player.sendSystemMessage(Component.literal("you found " + oreType.name + " deposit!").withStyle(ChatFormatting.GREEN), true);
                        continue; // игрок уже в центре чанка – пропускаем
                    }

                    // Нормализуем и масштабируем на 2 (как было в оригинале)
                    Vec3 dirToTarget = toTarget.normalize();
                    Vec3 lookVec = dirToTarget.scale(2);

                    Vec3 p = eyePos.add(lookVec.scale(2));
                    level.sendParticles(Spow_deposits.ITEM_PARTICLES.get(), p.x, p.y, p.z, 0, found.get(type).ordinal(), 3, 0, 1);

                    for(int i = 2; i < 9 ; i++){
                        Vec3 pos = eyePos.add(lookVec.scale(i));

                        level.sendParticles(Spow_deposits.LOCATOR_PARTICLES.get(), pos.x + 0.5, pos.y + 1.0, pos.z + 0.5, 0, lookVec.x, i * 3, lookVec.z, 1d);
                    }
                }

                List<ServerPlayer> players = level.players();
                for(ServerPlayer other : players){
                    Item inHand = other.getItemInHand(other.getUsedItemHand()).getItem();
                    if(inHand == Spow_deposits.LOCATOR.get()){
                       ChunkPos chunkPos = new ChunkPos(other.getOnPos());

                        double targetX = (chunkPos.x << 4) + 8;   // центральный блок по X
                        double targetZ = (chunkPos.z << 4) + 8;   // центральный блок по Z
                        Vec3 targetPos = new Vec3(targetX, eyePos.y, targetZ);

                        // Вектор от игрока к центру чанка
                        Vec3 toTarget = targetPos.subtract(eyePos);

                        if(other.getId() == player.getId()){
                            continue;
                        }

                        if (toTarget.lengthSqr() <= 32 ){
                            continue; // игрок уже в центре чанка – пропускаем
                        }

                        // Нормализуем и масштабируем на 2 (как было в оригинале)
                        Vec3 dirToTarget = toTarget.normalize();
                        Vec3 lookVec = dirToTarget.scale(2);

                        Vec3 p = eyePos.add(lookVec.scale(2));
                        level.sendParticles(Spow_deposits.PlAYER_PARTICLES.get(), p.x, p.y, p.z, 0, other.getId(), 3, 0, 1);

                        for(int i = 2; i < 5 ; i++){
                            Vec3 pos = eyePos.add(lookVec.scale(i));

                            level.sendParticles(Spow_deposits.LOCATOR_PARTICLES.get(), pos.x + 0.5, pos.y + 1.0, pos.z + 0.5, 0, lookVec.x, i * 3, lookVec.z, 1d);
                        }
                    }
                }
            }
        });
        contextSupplier.get().setPacketHandled(true);
    }

    public static LocatorToServerPacket decode(FriendlyByteBuf buf) {
        return new LocatorToServerPacket(buf.readInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(searchRadius);
    }
}

