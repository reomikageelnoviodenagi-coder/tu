package com.saiyanpower.network;

import com.saiyanpower.client.ClientHandler;
import com.saiyanpower.data.PlayerStats;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server -> client: your full stats. */
public class SyncPacket {
    public final int[] levels;
    public final int exp;
    public final int form;
    public final float ki;
    public final int cutsceneType;

    public SyncPacket(int[] levels, int exp, int form, float ki, int cutsceneType) {
        this.levels = levels;
        this.exp = exp;
        this.form = form;
        this.ki = ki;
        this.cutsceneType = cutsceneType;
    }

    public static void encode(SyncPacket m, FriendlyByteBuf buf) {
        for (int i = 0; i < PlayerStats.STAT_COUNT; i++) buf.writeVarInt(m.levels[i]);
        buf.writeVarInt(m.exp);
        buf.writeVarInt(m.form);
        buf.writeFloat(m.ki);
        buf.writeVarInt(m.cutsceneType);
    }

    public static SyncPacket decode(FriendlyByteBuf buf) {
        int[] lv = new int[PlayerStats.STAT_COUNT];
        for (int i = 0; i < lv.length; i++) lv[i] = buf.readVarInt();
        return new SyncPacket(lv, buf.readVarInt(), buf.readVarInt(), buf.readFloat(), buf.readVarInt());
    }

    public static void handle(SyncPacket m, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHandler.onSync(m)));
        c.setPacketHandled(true);
    }
}
