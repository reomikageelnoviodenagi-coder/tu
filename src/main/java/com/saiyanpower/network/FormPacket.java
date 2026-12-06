package com.saiyanpower.network;

import com.saiyanpower.client.ClientHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/** Server -> everyone: this player is now in this form (so others can see the golden hair). */
public class FormPacket {
    public final UUID uuid;
    public final int form;

    public FormPacket(UUID uuid, int form) {
        this.uuid = uuid;
        this.form = form;
    }

    public static void encode(FormPacket m, FriendlyByteBuf buf) {
        buf.writeUUID(m.uuid);
        buf.writeVarInt(m.form);
    }

    public static FormPacket decode(FriendlyByteBuf buf) {
        return new FormPacket(buf.readUUID(), buf.readVarInt());
    }

    public static void handle(FormPacket m, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHandler.onForm(m)));
        c.setPacketHandled(true);
    }
}
