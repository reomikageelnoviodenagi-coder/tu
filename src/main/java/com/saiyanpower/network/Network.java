package com.saiyanpower.network;

import com.saiyanpower.SaiyanMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Network {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(SaiyanMod.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    // Actions 0..3 = upgrade stat (strength, resistance, speed, health)
    public static final int ACTION_SSJ = 10;
    public static final int ACTION_KAIOKEN = 11;
    public static final int ACTION_SSJ4 = 12;
    public static final int ACTION_SSJ3 = 13;
    public static final int ACTION_KAMEHAMEHA = 20;
    public static final int ACTION_KI_BLAST = 21;
    public static final int ACTION_GENKIDAMA = 22;
    public static final int ACTION_DRAGON_FIST = 23;
    public static final int ACTION_METEOR = 24;
    public static final int ACTION_BARRAGE = 25;

    private Network() {}

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, ActionPacket.class, ActionPacket::encode, ActionPacket::decode, ActionPacket::handle);
        CHANNEL.registerMessage(id++, SyncPacket.class, SyncPacket::encode, SyncPacket::decode, SyncPacket::handle);
        CHANNEL.registerMessage(id++, FormPacket.class, FormPacket::encode, FormPacket::decode, FormPacket::handle);
    }
}
