package com.gravityfruit.animation;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ComboTracker {
    private static final Map<UUID, Integer> COMBO_STEP = new HashMap<>();
    private static final Map<UUID, Long> LAST_HIT_MS = new HashMap<>();
    private static final long RESET_WINDOW_MS = 1400L;

    public static int nextComboStep(UUID playerId) {
        long now = System.currentTimeMillis();
        long last = LAST_HIT_MS.getOrDefault(playerId, 0L);
        int step = (now - last > RESET_WINDOW_MS) ? 1 : (COMBO_STEP.getOrDefault(playerId, 0) % 4) + 1;
        COMBO_STEP.put(playerId, step);
        LAST_HIT_MS.put(playerId, now);
        return step;
    }
}
