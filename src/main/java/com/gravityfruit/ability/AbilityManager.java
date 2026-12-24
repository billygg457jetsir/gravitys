package com.gravityfruit.ability;

import com.gravityfruit.config.GravityConfig;
import com.gravityfruit.data.GravityPlayerData;
import com.gravityfruit.data.GravityStateManager;
import net.minecraft.server.network.ServerPlayerEntity;

public class AbilityManager {
    private static final long PACKET_RATE_LIMIT_MS = 80L;

    public static void handleAbilityRequest(ServerPlayerEntity player, AbilityType type) {
        GravityStateManager manager = GravityStateManager.get(player.getServer());
        GravityPlayerData data = manager.getOrCreate(player.getUuid());

        long now = System.currentTimeMillis();
        if (now - data.getLastPacketTimeMs() < PACKET_RATE_LIMIT_MS) {
            return;
        }
        data.setLastPacketTimeMs(now);

        if (!data.hasFruit()) {
            return;
        }
        if (data.isOnCooldown(type)) {
            return;
        }

        GravityConfig cfg = GravityConfig.get();
        double cost = getEnergyCost(type, cfg);
        if (data.getEnergy() < cost) {
            return;
        }

        if (type == AbilityType.C) {
            MeteorAbility.startCharging(player, data);
            manager.syncToPlayer(player);
            return;
        }

        data.setEnergy(data.getEnergy() - cost);
        data.setCooldownSeconds(type, getCooldown(type, cfg));

        switch (type) {
            case M1 -> GravityCombatAbility.execute(player);
            case Z -> GravityPullAbility.execute(player);
            case X -> GravityPushAbility.execute(player);
            case V -> GravityFieldAbility.execute(player);
            case F -> BlackHoleAbility.execute(player);
            default -> {}
        }

        manager.markDirty();
        manager.syncToPlayer(player);
    }

    public static void handleMeteorRelease(ServerPlayerEntity player) {
        GravityStateManager manager = GravityStateManager.get(player.getServer());
        GravityPlayerData data = manager.getOrCreate(player.getUuid());
        if (!data.hasFruit() || !data.isChargingMeteor()) {
            return;
        }
        MeteorAbility.release(player, data, manager);
    }

    private static double getEnergyCost(AbilityType type, GravityConfig cfg) {
        return switch (type) {
            case M1 -> cfg.m1Energy;
            case Z -> cfg.zEnergy;
            case X -> cfg.xEnergy;
            case C -> cfg.cEnergy;
            case V -> cfg.vEnergy;
            case F -> cfg.fEnergy;
        };
    }

    private static double getCooldown(AbilityType type, GravityConfig cfg) {
        return switch (type) {
            case M1 -> cfg.m1Cooldown;
            case Z -> cfg.zCooldown;
            case X -> cfg.xCooldown;
            case C -> cfg.cCooldown;
            case V -> cfg.vCooldown;
            case F -> cfg.fCooldown;
        };
    }
}
