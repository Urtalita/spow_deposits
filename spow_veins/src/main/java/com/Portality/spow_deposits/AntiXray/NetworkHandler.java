package com.Portality.spow_deposits.AntiXray;

import com.Portality.spow_deposits.Spow_deposits;
import com.Portality.spow_deposits.locator.LocatorToServerPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class NetworkHandler {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Spow_deposits.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int id = 0;
    private static int nextId() { return id++; }

    public static void register() {
        INSTANCE.registerMessage(nextId(), RunXrayCheckPacket.class,
                RunXrayCheckPacket::encode, RunXrayCheckPacket::decode, RunXrayCheckPacket::handle);

        INSTANCE.registerMessage(nextId(), CheckResultPacket.class,
                CheckResultPacket::encode, CheckResultPacket::decode, CheckResultPacket::handle);

        INSTANCE.registerMessage(nextId(), LocatorToServerPacket.class,
                LocatorToServerPacket::encode, LocatorToServerPacket::decode, LocatorToServerPacket::handle);
    }
}
