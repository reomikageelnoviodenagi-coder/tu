package com.saiyanpower.client;

import com.saiyanpower.SaiyanMod;
import com.saiyanpower.data.ClientData;
import com.saiyanpower.data.PlayerStats;
import com.saiyanpower.network.ActionPacket;
import com.saiyanpower.network.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SaiyanMod.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    private static void send(int action) {
        Network.CHANNEL.sendToServer(new ActionPacket(action));
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (ClientData.cutsceneTicks > 0) ClientData.cutsceneTicks--;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        while (Keys.MENU.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new StatsScreen());
        }
        while (Keys.SSJ.consumeClick()) send(Network.ACTION_SSJ);
        while (Keys.SSJ3.consumeClick()) send(Network.ACTION_SSJ3);
        while (Keys.SSJ4.consumeClick()) send(Network.ACTION_SSJ4);
        while (Keys.KAIOKEN.consumeClick()) send(Network.ACTION_KAIOKEN);
        while (Keys.KAMEHAMEHA.consumeClick()) send(Network.ACTION_KAMEHAMEHA);
        while (Keys.GENKIDAMA.consumeClick()) send(Network.ACTION_GENKIDAMA);
        while (Keys.DRAGON_FIST.consumeClick()) send(Network.ACTION_DRAGON_FIST);
        while (Keys.METEOR.consumeClick()) send(Network.ACTION_METEOR);
        while (Keys.BARRAGE.consumeClick()) send(Network.ACTION_BARRAGE);
        // ki blasts can be held down
        while (Keys.KI_BLAST.consumeClick()) { /* clear queued clicks */ }
        if (mc.screen == null && Keys.KI_BLAST.isDown()) send(Network.ACTION_KI_BLAST);
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        GuiGraphics g = e.getGuiGraphics();
        int w = e.getWindow().getGuiScaledWidth();
        int h = e.getWindow().getGuiScaledHeight();

        if (ClientData.cutsceneTicks > 0) {
            if (ClientData.cutsceneType == 5) GenkidamaCutscene.render(g, w, h, e.getPartialTick());
            else if (ClientData.cutsceneType == 4) Ssj3Cutscene.render(g, w, h, e.getPartialTick());
            else if (ClientData.cutsceneType == 3) Ssj4Cutscene.render(g, w, h, e.getPartialTick());
            else if (ClientData.cutsceneType == 2) KaiokenCutscene.render(g, w, h, e.getPartialTick());
            else CutsceneRenderer.render(g, w, h, e.getPartialTick());
            return;
        }
        if (mc.options.hideGui || ClientData.form == PlayerStats.FORM_NONE) return;

        int form = ClientData.form;
        boolean sup = PlayerStats.isSuper(form);
        int accent = (form == PlayerStats.FORM_SSJ || form == PlayerStats.FORM_SSJ3) ? 0xFFD21A : 0xFF4040;
        String name = form == PlayerStats.FORM_SSJ4 ? "SUPER SAIYAN 4"
                : form == PlayerStats.FORM_SSJ3 ? "SUPER SAIYAN 3"
                : form == PlayerStats.FORM_SSJ ? "SUPER SAIYAN" : "KAIOKEN x2";

        int bw = 110;
        int bh = 8;
        int x = w - bw - 14;
        int y = h - 30;

        g.fill(x - 6, y - 17, x + bw + 6, y + bh + 6, 0x99000000);
        g.renderOutline(x - 6, y - 17, bw + 12, bh + 23, 0xFF000000 | accent);
        g.drawString(mc.font, name, x, y - 13, accent, true);

        if (sup) {
            float ratio = Mth.clamp(ClientData.ki / PlayerStats.MAX_KI, 0.0F, 1.0F);
            int fill = (int) (bw * ratio);
            g.fill(x, y, x + bw, y + bh, 0xFF1A1A1A);
            if (fill > 0) {
                if (form == PlayerStats.FORM_SSJ4) g.fillGradient(x, y, x + fill, y + bh, 0xFFFF9A8A, 0xFFE01E1E);
                else g.fillGradient(x, y, x + fill, y + bh, 0xFF9AD8FF, 0xFF1E6FE0);
            }
            g.renderOutline(x - 1, y - 1, bw + 2, bh + 2, 0xFFFFFFFF);
            g.drawString(mc.font, "KI " + (int) ClientData.ki, x + bw - 38, y - 13, 0x7FC8FF, true);
        }
    }

    /**
     * With 280 hearts (Super Saiyan 4) the vanilla heart rows would cover the screen,
     * so above 50 hearts a compact health bar is drawn instead.
     */
    @SubscribeEvent
    public static void onOverlayPre(RenderGuiOverlayEvent.Pre e) {
        if (e.getOverlay() != VanillaGuiOverlay.PLAYER_HEALTH.type()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        float max = mc.player.getMaxHealth();
        if (max <= 100.0F) return;
        e.setCanceled(true);

        GuiGraphics g = e.getGuiGraphics();
        int w = e.getWindow().getGuiScaledWidth();
        int h = e.getWindow().getGuiScaledHeight();
        float hp = Mth.clamp(mc.player.getHealth(), 0.0F, max);
        int x = w / 2 - 91;
        int y = h - 39;
        int bw = 81;
        int fill = (int) (bw * (hp / max));
        g.fill(x - 1, y - 1, x + bw + 1, y + 10, 0xFF000000);
        g.fill(x, y, x + bw, y + 9, 0xFF3A0A0A);
        if (fill > 0) g.fillGradient(x, y, x + fill, y + 9, 0xFFFF5050, 0xFFB01010);
        g.drawCenteredString(mc.font, Math.round(hp / 2.0F) + " / " + Math.round(max / 2.0F), x + bw / 2, y + 1, 0xFFFFFF);

        if (mc.gui instanceof ForgeGui gui) gui.leftHeight += 10;
    }

    /** With 4x speed the vanilla FOV effect becomes extreme, so keep it tame. */
    @SubscribeEvent
    public static void onFov(ComputeFovModifierEvent e) {
        e.setNewFovModifier(Mth.clamp(e.getNewFovModifier(), 0.9F, 1.2F));
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut e) {
        ClientData.reset();
    }
}
