package com.saiyanpower.data;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Client-side copy of the data (plain fields only, safe to load anywhere). */
public final class ClientData {
    public static final int CUTSCENE_TICKS = 70;           // Super Saiyan cutscene
    public static final int KAIOKEN_CUTSCENE_TICKS = 40;   // Kaioken cutscene
    public static final int SSJ4_CUTSCENE_TICKS = 130;     // Super Saiyan 4 cutscene
    public static final int SSJ4_FLASH_TICK = 62;          // the moment the SSJ4 look appears
    public static final int SSJ3_CUTSCENE_TICKS = 100;     // Super Saiyan 3 cutscene
    public static final int SSJ3_FLASH_TICK = 45;          // the moment the SSJ3 hair appears
    public static final int GENKI_CUTSCENE_TICKS = 720;    // the 36 second Genkidama cutscene

    public static final int[] levels = new int[PlayerStats.STAT_COUNT];
    public static int exp = 0;
    public static int form = 0;
    public static float ki = PlayerStats.MAX_KI;
    public static int cutsceneTicks = 0;
    public static int cutsceneType = 0; // 1 = Super Saiyan, 2 = Kaioken, 3 = Super Saiyan 4, 4 = Super Saiyan 3, 5 = Genkidama
    public static int cutsceneTotal = 0;
    public static int cutsceneFlashTick = 0;
    public static int cutscenePrevForm = 0;
    public static UUID localId = null;

    /** Forms of every player we know about (used to draw the hair, costume and aura). */
    public static final Map<UUID, Integer> FORMS = new HashMap<>();

    private ClientData() {}

    public static int getForm(UUID id) { return FORMS.getOrDefault(id, 0); }

    /**
     * The form to DRAW for this player. During the SSJ4 cutscene the local player keeps looking
     * like their old form until the flash, so the new look appears right when the screen flashes.
     */
    public static int displayedForm(UUID id) {
        if (id.equals(localId) && cutsceneTicks > 0 && cutsceneFlashTick > 0) {
            int elapsed = cutsceneTotal - cutsceneTicks;
            if (elapsed < cutsceneFlashTick) return cutscenePrevForm;
        }
        return getForm(id);
    }

    public static void reset() {
        for (int i = 0; i < levels.length; i++) levels[i] = 0;
        exp = 0;
        form = 0;
        ki = PlayerStats.MAX_KI;
        cutsceneTicks = 0;
        cutsceneType = 0;
        cutsceneTotal = 0;
        cutsceneFlashTick = 0;
        cutscenePrevForm = 0;
        localId = null;
        FORMS.clear();
    }
}
