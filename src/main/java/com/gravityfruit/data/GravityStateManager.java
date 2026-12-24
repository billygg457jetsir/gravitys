package com.gravityfruit.data;

import com.gravityfruit.GravityFruitMod;
import com.gravityfruit.ability.AbilityType;
import com.gravityfruit.ability.MeteorAbility;
import com.gravityfruit.config.GravityConfig;
import com.gravityfruit.network.SyncPlayerStateS2CPacket;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GravityStateManager extends PersistentState {
    private static final String STATE_KEY = GravityFruitMod.MOD_ID + "_state";
    private final Map<UUID, GravityPlayerData> players = new HashMap<>();
    private int syncCounter = 0;

    public static GravityStateManager get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(
            GravityStateManager::fromNbt,
            GravityStateManager::new,
            STATE_KEY
        );
    }

    public GravityPlayerData getOrCreate(UUID uuid) {
        return players.computeIfAbsent(uuid, k -> new GravityPlayerData());
    }

    public void tickPlayer(ServerPlayerEntity player) {
        GravityPlayerData data = getOrCreate(player.getUuid());
        if (!data.hasFruit()) {
            return;
        }

        GravityConfig cfg = GravityConfig.get();
        data.setEnergy(data.getEnergy() + (cfg.energyRegenPerSecond / 20.0));

        if (data.isChargingMeteor()) {
            int nextCharge = data.getMeteorChargeTicks() + 1;
            data.setMeteorChargeTicks(nextCharge);
            MeteorAbility.tickChargingEffects(player, nextCharge);

            if (nextCharge >= cfg.meteorMaxChargeTicks && cfg.meteorAutoReleaseOnMax) {
                MeteorAbility.release(player, data, this);
            }
        }

        if (++syncCounter % 5 == 0) {
            syncToPlayer(player);
        }
    }

    public void syncToPlayer(ServerPlayerEntity player) {
        GravityPlayerData data = getOrCreate(player.getUuid());
        Map<AbilityType, Long> remaining = new java.util.EnumMap<>(AbilityType.class);
        for (AbilityType type : AbilityType.values()) {
            remaining.put(type, data.getRemainingCooldownMs(type));
        }
        SyncPlayerStateS2CPacket.send(player, data.hasFruit(), data.getEnergy(), data.getMaxEnergy(),
            data.isChargingMeteor(), data.getMeteorChargeTicks(), remaining);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtCompound playersNbt = new NbtCompound();
        for (Map.Entry<UUID, GravityPlayerData> entry : players.entrySet()) {
            playersNbt.put(entry.getKey().toString(), entry.getValue().toNbt());
        }
        nbt.put("Players", playersNbt);
        return nbt;
    }

    public static GravityStateManager fromNbt(NbtCompound nbt) {
        GravityStateManager manager = new GravityStateManager();
        if (nbt.contains("Players")) {
            NbtCompound playersNbt = nbt.getCompound("Players");
            for (String key : playersNbt.getKeys()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    GravityPlayerData data = new GravityPlayerData();
                    data.fromNbt(playersNbt.getCompound(key));
                    manager.players.put(uuid, data);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return manager;
    }
}
