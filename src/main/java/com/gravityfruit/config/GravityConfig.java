package com.gravityfruit.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.gravityfruit.GravityFruitMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class GravityConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("gravityfruit.json");
    private static GravityConfig INSTANCE = new GravityConfig();

    public boolean allowPvp = true;
    public boolean allowMeteorBlockDestruction = false;
    public int maxTargetsPerAbility = 24;
    public double maxEnergy = 100.0;
    public double energyRegenPerSecond = 8.0;

    // Damage
    public float m1BaseDamage = 6.0f;
    public float zPullDamage = 7.0f;
    public float xPushDamage = 9.0f;
    public float cMeteorBaseDamage = 28.0f;
    public float vFieldTickDamage = 2.5f;
    public float fBlackHoleFinishDamage = 22.0f;

    // Cooldowns (seconds)
    public double m1Cooldown = 0.35;
    public double zCooldown = 6.0;
    public double xCooldown = 7.0;
    public double cCooldown = 18.0;
    public double vCooldown = 14.0;
    public double fCooldown = 22.0;

    // Energy cost
    public double m1Energy = 2.0;
    public double zEnergy = 18.0;
    public double xEnergy = 20.0;
    public double cEnergy = 45.0;
    public double vEnergy = 35.0;
    public double fEnergy = 55.0;

    // Ranges & durations
    public double zPullRadius = 9.0;
    public int zPullDurationTicks = 30;
    public double xPushRadius = 8.5;
    public double vFieldRadius = 7.5;
    public int vFieldDurationTicks = 120;
    public double fBlackHoleRadius = 12.0;
    public int fBlackHoleDurationTicks = 90;

    // Meteor settings
    public int meteorMaxChargeTicks = 60;
    public boolean meteorAutoReleaseOnMax = false;
    public double meteorSpeed = 2.4;
    public float meteorScale = 3.5f;
    public double meteorExplosionRadius = 9.0;
    public List<Double> chargePowerMultipliers = List.of(1.0, 1.35, 1.75);

    // World protection
    public double spawnProtectionRadius = 16.0;
    public List<String> allowedBreakableBlocks = List.of(
        "minecraft:dirt", "minecraft:grass_block", "minecraft:stone",
        "minecraft:cobblestone", "minecraft:sand", "minecraft:gravel",
        "minecraft:netherrack", "minecraft:deepslate"
    );

    public static GravityConfig get() {
        return INSTANCE;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                GravityConfig loaded = GSON.fromJson(json, GravityConfig.class);
                if (loaded != null) {
                    INSTANCE = loaded;
                }
            } catch (IOException e) {
                GravityFruitMod.LOGGER.error("Failed to load gravityfruit.json, using defaults", e);
            }
        } else {
            save();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(INSTANCE));
        } catch (IOException e) {
            GravityFruitMod.LOGGER.error("Failed to save gravityfruit.json", e);
        }
    }
}
