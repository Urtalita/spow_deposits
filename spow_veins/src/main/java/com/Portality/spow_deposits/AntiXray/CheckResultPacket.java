package com.Portality.spow_deposits.AntiXray;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.function.Supplier;

public class CheckResultPacket {
    boolean isUsing;

    public CheckResultPacket(boolean isUsing) {
        this.isUsing = isUsing;
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        contextSupplier.get().enqueueWork(() -> {
            ServerPlayer player = contextSupplier.get().getSender();
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                if(isUsing){
                    MutableComponent component = MutableComponent.create(player.getName().getContents());
                    server.getPlayerList().broadcastSystemMessage(Component.literal("Server: ").withStyle(ChatFormatting.GOLD).append(component).append(" kicked from the server because of Xray usage").withStyle(ChatFormatting.RED), false);
                    player.connection.onDisconnect(Component.literal("XRay detected, you still can rejoin").withStyle(ChatFormatting.YELLOW));
                } else {
                    MutableComponent component = MutableComponent.create(player.getName().getContents());
                    server.getPlayerList().broadcastSystemMessage(Component.literal("Server: ").withStyle(ChatFormatting.GOLD).append(component).append(" is not using Xray").withStyle(ChatFormatting.GREEN), false);
                }
            }
        });
        contextSupplier.get().setPacketHandled(true);
    }

    public static CheckResultPacket decode(FriendlyByteBuf buf) {
        return new CheckResultPacket(buf.readBoolean());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(isUsing);
    }
}

