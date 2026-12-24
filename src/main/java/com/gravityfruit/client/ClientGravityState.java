package com.gravityfruit.client;

import com.gravityfruit.ability.AbilityType;
import com.gravityfruit.config.GravityConfig;

import java.util.EnumMap;
import java.util.Map;

public class ClientGravityState {
    private static boolean hasFruit = false;
    private static double energy = 100.0;
    private static double maxEnergy = 100.0;
    private static boolean chargingMeteor = false;
    private static int meteorChargeTicks = 0;
    private static long lastSyncMs = 0L;
    private static Map<AbilityType, Long> cooldownRemainingMs = new EnumMap<>(AbilityType.class);

    public static void update(boolean fruit, double currentEnergy, double max, boolean charging,
                              int chargeTicks, Map<AbilityType, Long> cds) {
        hasFruit = fruit;
        energy = currentEnergy;
        maxEnergy = max;
        chargingMeteor = charging;
        meteorChargeTicks = chargeTicks;
        cooldownRemainingMs = cds;
        lastSyncMs = System.currentTimeMillis();
    }

    public static boolean hasFruit() { return hasFruit; }
    public static double getEnergy() { return energy; }
    public static double getMaxEnergy() { return maxEnergy; }
    public static boolean isChargingMeteor() { return chargingMeteor; }
    public static int getMeteorChargeTicks() { return meteorChargeTicks; }

    public static double getRemainingCooldownSeconds(AbilityType type) {
        long baseMs = cooldownRemainingMs.getOrDefault(type, 0L);
        long elapsed = System.currentTimeMillis() - lastSyncMs;
        return Math.max(0.0, (baseMs - elapsed) / 1000.0);
    }

    public static int getMeteorChargeLevel() {
        int max = Math.max(1, GravityConfig.get().meteorMaxChargeTicks);
        double ratio = (double) meteorChargeTicks / max;
        if (ratio >= 0.75) return 3;
        if (ratio >= 0.35) return 2;
        return 1;
    }
}
