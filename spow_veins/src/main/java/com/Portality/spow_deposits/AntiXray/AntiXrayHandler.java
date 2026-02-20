package com.Portality.spow_deposits.AntiXray;
import com.Portality.spow_deposits.Spow_deposits;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.logging.Level;

@Mod.EventBusSubscriber(modid = Spow_deposits.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class AntiXrayHandler {

    @SubscribeEvent
    public static void onResourceReload(TextureStitchEvent.Post event) {
        Player player = Minecraft.getInstance().player;

        if(player != null){
            if (event.getAtlas().location().equals(InventoryMenu.BLOCK_ATLAS)) {
                XRayDetector.detectXrayByBruteForce();
            }
        }
    }

    public static void ifDetected(){
        Player player = Minecraft.getInstance().player;
        player.sendSystemMessage(Component.literal("Xray was detected").withStyle(ChatFormatting.RED));
        player.playSound(SoundEvents.ITEM_BREAK);

        NetworkHandler.INSTANCE.sendToServer(new CheckResultPacket(true));
    }

    public static void notDetected(){

    }
}