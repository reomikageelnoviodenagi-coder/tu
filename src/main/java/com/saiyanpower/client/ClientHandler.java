package com.saiyanpower.client;

import com.saiyanpower.data.ClientData;
import com.saiyanpower.network.FormPacket;
import com.saiyanpower.network.SyncPacket;
import net.minecraft.client.Minecraft;

/** Only ever called on the client (through DistExecutor). */
public final class ClientHandler {
    private ClientHandler() {}

    public static void onSync(SyncPacket m) {
        int previousForm = ClientData.form;
        System.arraycopy(m.levels, 0, ClientData.levels, 0, ClientData.levels.length);
        ClientData.exp = m.exp;
        ClientData.form = m.form;
        ClientData.ki = m.ki;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            ClientData.localId = mc.player.getUUID();
            ClientData.FORMS.put(mc.player.getUUID(), m.form);
        }
        if (m.cutsceneType == 1) {
            startCutscene(1, ClientData.CUTSCENE_TICKS, 30, previousForm);
        } else if (m.cutsceneType == 2) {
            startCutscene(2, ClientData.KAIOKEN_CUTSCENE_TICKS, 5, previousForm);
        } else if (m.cutsceneType == 3) {
            startCutscene(3, ClientData.SSJ4_CUTSCENE_TICKS, ClientData.SSJ4_FLASH_TICK, previousForm);
        } else if (m.cutsceneType == 4) {
            startCutscene(4, ClientData.SSJ3_CUTSCENE_TICKS, ClientData.SSJ3_FLASH_TICK, previousForm);
        } else if (m.cutsceneType == 5) {
            startCutscene(5, ClientData.GENKI_CUTSCENE_TICKS, 0, previousForm);
        }
    }

    private static void startCutscene(int type, int ticks, int flashTick, int previousForm) {
        ClientData.cutsceneType = type;
        ClientData.cutsceneTicks = ticks;
        ClientData.cutsceneTotal = ticks;
        ClientData.cutsceneFlashTick = flashTick;
        ClientData.cutscenePrevForm = previousForm;
    }

    public static void onForm(FormPacket m) {
        ClientData.FORMS.put(m.uuid, m.form);
    }
}
