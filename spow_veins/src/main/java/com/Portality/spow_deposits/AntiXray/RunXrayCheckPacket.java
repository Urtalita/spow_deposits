package com.Portality.spow_deposits.AntiXray;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class RunXrayCheckPacket {
    public RunXrayCheckPacket() {

    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        contextSupplier.get().enqueueWork(() -> {
            run(contextSupplier);
        });
        contextSupplier.get().setPacketHandled(true);
    }

    @OnlyIn(Dist.CLIENT)
    private static void run(Supplier<NetworkEvent.Context> contextSupplier){
        if(FMLEnvironment.dist.isClient()){
            Player player = Minecraft.getInstance().player;
            player.sendSystemMessage(Component.literal("Checking for XRay").withStyle(ChatFormatting.YELLOW));

            XRayDetector.detectXrayByBruteForce();
        }
    }

    public static RunXrayCheckPacket decode(FriendlyByteBuf buf) {
        return new RunXrayCheckPacket();
    }

    public void encode(FriendlyByteBuf buf) {

    }
}

