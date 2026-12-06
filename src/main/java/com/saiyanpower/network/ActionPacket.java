package com.saiyanpower.network;

import com.saiyanpower.server.ServerLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> server: "I pressed something". */
public class ActionPacket {
    public final int action;

    public ActionPacket(int action) { this.action = action; }

    public static void encode(ActionPacket m, FriendlyByteBuf buf) { buf.writeVarInt(m.action); }

    public static ActionPacket decode(FriendlyByteBuf buf) { return new ActionPacket(buf.readVarInt()); }

    public static void handle(ActionPacket m, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> {
            ServerPlayer p = c.getSender();
            if (p != null) ServerLogic.handleAction(p, m.action);
        });
        c.setPacketHandled(true);
    }
}
