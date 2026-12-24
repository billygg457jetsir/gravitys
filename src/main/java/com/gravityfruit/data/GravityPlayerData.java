package com.gravityfruit.data;

import com.gravityfruit.ability.AbilityType;
import com.gravityfruit.config.GravityConfig;
import net.minecraft.nbt.NbtCompound;

import java.util.EnumMap;
import java.util.Map;

public class GravityPlayerData {
    private boolean hasFruit = false;
    private double energy = GravityConfig.get().maxEnergy;
    private double maxEnergy = GravityConfig.get().maxEnergy;
    private boolean chargingMeteor = false;
    private int meteorChargeTicks = 0;
    private long lastPacketTimeMs = 0;
    private final Map<AbilityType, Long> cooldownEndMillis = new EnumMap<>(AbilityType.class);

    public boolean hasFruit() { return hasFruit; }
    public void setHasFruit(boolean hasFruit) { this.hasFruit = hasFruit; }

    public double getEnergy() { return energy; }
    public void setEnergy(double energy) { this.energy = Math.max(0.0, Math.min(maxEnergy, energy)); }

    public double getMaxEnergy() { return maxEnergy; }

    public boolean isChargingMeteor() { return chargingMeteor; }
    public void setChargingMeteor(boolean chargingMeteor) { this.chargingMeteor = chargingMeteor; }

    public int getMeteorChargeTicks() { return meteorChargeTicks; }
    public void setMeteorChargeTicks(int meteorChargeTicks) { this.meteorChargeTicks = Math.max(0, meteorChargeTicks); }

    public long getLastPacketTimeMs() { return lastPacketTimeMs; }
    public void setLastPacketTimeMs(long lastPacketTimeMs) { this.lastPacketTimeMs = lastPacketTimeMs; }

    public boolean isOnCooldown(AbilityType type) {
        long now = System.currentTimeMillis();
        return now < cooldownEndMillis.getOrDefault(type, 0L);
    }

    public long getRemainingCooldownMs(AbilityType type) {
        return Math.max(0L, cooldownEndMillis.getOrDefault(type, 0L) - System.currentTimeMillis());
    }

    public void setCooldownSeconds(AbilityType type, double seconds) {
        cooldownEndMillis.put(type, System.currentTimeMillis() + (long) (seconds * 1000.0));
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putBoolean("HasFruit", hasFruit);
        nbt.putDouble("Energy", energy);
        nbt.putDouble("MaxEnergy", maxEnergy);
        NbtCompound cd = new NbtCompound();
        for (AbilityType type : AbilityType.values()) {
            cd.putLong(type.name(), cooldownEndMillis.getOrDefault(type, 0L));
        }
        nbt.put("Cooldowns", cd);
        return nbt;
    }

    public void fromNbt(NbtCompound nbt) {
        this.hasFruit = nbt.getBoolean("HasFruit");
        this.maxEnergy = nbt.contains("MaxEnergy") ? nbt.getDouble("MaxEnergy") : GravityConfig.get().maxEnergy;
        this.energy = nbt.contains("Energy") ? nbt.getDouble("Energy") : this.maxEnergy;
        if (nbt.contains("Cooldowns")) {
            NbtCompound cd = nbt.getCompound("Cooldowns");
            for (AbilityType type : AbilityType.values()) {
                cooldownEndMillis.put(type, cd.getLong(type.name()));
            }
        }
    }
}
