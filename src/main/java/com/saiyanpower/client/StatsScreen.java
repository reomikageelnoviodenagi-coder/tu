package com.saiyanpower.client;

import com.saiyanpower.data.ClientData;
import com.saiyanpower.data.PlayerStats;
import com.saiyanpower.network.ActionPacket;
import com.saiyanpower.network.Network;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The upgrade menu (U). */
public class StatsScreen extends Screen {
    private static final int ROW = 28;
    private static final int[] BAR_COLORS = {0xFFE04040, 0xFF4080E0, 0xFF40E0A0, 0xFFE040A0};

    public StatsScreen() {
        super(Component.literal("Saiyan Power"));
    }

    private int top() {
        return this.height / 2 - 50;
    }

    @Override
    protected void init() {
        for (int i = 0; i < PlayerStats.STAT_COUNT; i++) {
            final int stat = i;
            this.addRenderableWidget(Button.builder(Component.literal("+"),
                            b -> Network.CHANNEL.sendToServer(new ActionPacket(stat)))
                    .bounds(this.width / 2 + 118, top() + i * ROW - 5, 22, 20)
                    .build());
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        this.renderBackground(g);
        int cx = this.width / 2;
        int top = top();

        // panel
        int px1 = cx - 150;
        int px2 = cx + 150;
        int py1 = top - 56;
        int py2 = top + 4 * ROW + 104;
        g.fill(px1, py1, px2, py2, 0xCC101018);
        g.renderOutline(px1, py1, px2 - px1, py2 - py1, 0xFFFFD21A);

        g.drawCenteredString(this.font, "SAIYAN POWER", cx, top - 46, 0xFFD21A);
        g.drawCenteredString(this.font, "Points: " + ClientData.exp, cx, top - 32, 0xFFFFFF);

        for (int i = 0; i < PlayerStats.STAT_COUNT; i++) {
            int lvl = ClientData.levels[i];
            int y = top + i * ROW;
            g.drawString(this.font, PlayerStats.NAMES[i], cx - 140, y, 0xFFFFFF);
            g.drawString(this.font, "Lv " + lvl, cx - 140, y + 10, 0xAAAAAA);

            // level bar
            int bx = cx - 70;
            int bw = 100;
            g.fill(bx, y + 1, bx + bw, y + 11, 0xFF222230);
            int fill = bw * lvl / PlayerStats.MAX_LEVEL;
            if (fill > 0) g.fill(bx, y + 1, bx + fill, y + 11, BAR_COLORS[i]);
            g.renderOutline(bx - 1, y, bw + 2, 12, 0xFF888899);
            String cost = lvl >= PlayerStats.MAX_LEVEL ? "MAX" : PlayerStats.upgradeCost(lvl) + " pts";
            g.drawString(this.font, cost, bx + bw + 6, y + 2, 0xCCCCCC);
        }

        int min = Math.min(Math.min(ClientData.levels[0], ClientData.levels[1]), Math.min(ClientData.levels[2], ClientData.levels[3]));
        int y = top + 4 * ROW + 2;
        g.drawCenteredString(this.font, (ClientData.levels[PlayerStats.SPEED] >= PlayerStats.FLY_LEVEL ? "Flight: UNLOCKED (double-tap jump)" : "Flight: Speed Lv 20"), cx, y, 0xA0E0FF);
        g.drawCenteredString(this.font, (min >= PlayerStats.KAIOKEN_LEVEL ? "Kaioken: UNLOCKED (K)" : "Kaioken: all stats Lv 10"), cx, y + 12, 0xFF6060);
        g.drawCenteredString(this.font, (min >= PlayerStats.SSJ_LEVEL ? "Super Saiyan: UNLOCKED (O)" : "Super Saiyan: all stats Lv 20"), cx, y + 24, 0xFFD21A);

        g.drawCenteredString(this.font, (min >= PlayerStats.SSJ3_LEVEL ? "Super Saiyan 3: UNLOCKED (X)" : "Super Saiyan 3: all stats Lv " + PlayerStats.SSJ3_LEVEL), cx, y + 36, 0xFFE070);
        g.drawCenteredString(this.font, (min >= PlayerStats.SSJ4_LEVEL ? "Super Saiyan 4: UNLOCKED (R)" : "Super Saiyan 4: all stats Lv " + PlayerStats.SSJ4_LEVEL), cx, y + 48, 0xFF5050);

        int bonus = (int) Math.round((PlayerStats.skillMult(ClientData.levels[PlayerStats.STRENGTH]) - 1.0) * 100.0);
        g.drawCenteredString(this.font, "Skill damage bonus: +" + bonus + "% (Strength above Lv 20)", cx, y + 64, 0xFFFFFF);

        super.render(g, mouseX, mouseY, partial);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (Keys.MENU.matches(key, scan)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
