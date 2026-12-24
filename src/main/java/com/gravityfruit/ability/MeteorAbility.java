package com.gravityfruit.ability;

import com.gravityfruit.config.GravityConfig;
import com.gravityfruit.data.GravityPlayerData;
import com.gravityfruit.data.GravityStateManager;
import com.gravityfruit.entity.MeteorEntity;
import com.gravityfruit.entity.ModEntities;
import com.gravityfruit.network.EffectSyncS2CPacket;
import com.gravityfruit.particle.GravityParticles;
import com.gravityfruit.physics.GravityPhysicsSystem;
import com.gravityfruit.physics.PhysicsForceType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

public class MeteorAbility {
    public static void startCharging(ServerPlayerEntity player, GravityPlayerData data) {
        data.setChargingMeteor(true);
        data.setMeteorChargeTicks(0);
        player.getServerWorld().playSound(null, player.getBlockPos(), SoundEvents.BLOCK_BEACON_AMBIENT, SoundCategory.PLAYERS, 1.2f, 0.5f);
    }

    public static void tickChargingEffects(ServerPlayerEntity player, int chargeTicks) {
        ServerWorld world = player.getServerWorld();
        int level = getChargeLevel(chargeTicks);
        double radius = 1.6 + level * 0.6;

        GravityParticles.spawnVortex(world, player.getPos().add(0, 1.0, 0), radius, 14 + level * 4, 0.6);
        world.spawnParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 2.2, player.getZ(), 6 * level, 0.8, 0.6, 0.8, 0.1);

        if (chargeTicks % 6 == 0) {
            GravityPhysicsSystem.applyForce(player, player.getPos(), 7.0, PhysicsForceType.LIFT, 0.25, 0.0f);
        }
    }

    public static void release(ServerPlayerEntity player, GravityPlayerData data, GravityStateManager manager) {
        if (!data.isChargingMeteor()) {
            return;
        }
        int chargeTicks = data.getMeteorChargeTicks();
        data.setChargingMeteor(false);
        data.setMeteorChargeTicks(0);

        GravityConfig cfg = GravityConfig.get();
        data.setCooldownSeconds(AbilityType.C, cfg.cCooldown);
        data.setEnergy(data.getEnergy() - cfg.cEnergy);
        manager.markDirty();
        manager.syncToPlayer(player);

        int level = getChargeLevel(chargeTicks);
        float mult = cfg.chargePowerMultipliers.get(Math.min(level - 1, cfg.chargePowerMultipliers.size() - 1)).floatValue();

        HitResult hit = player.raycast(48.0, 1.0f, false);
        Vec3d targetPos = hit.getPos();

        ServerWorld world = player.getServerWorld();
        MeteorEntity meteor = new MeteorEntity(ModEntities.METEOR, world);
        meteor.setPosition(targetPos.x, targetPos.y + 34.0, targetPos.z);
        meteor.configure(player.getUuid(), cfg.meteorScale * (0.85f + level * 0.15f), mult);
        world.spawnEntity(meteor);

        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 2.0f, 0.55f);
        EffectSyncS2CPacket.sendScreenShake(player, 0.45f * mult, 14);
    }

    public static int getChargeLevel(int chargeTicks) {
        int max = Math.max(1, GravityConfig.get().meteorMaxChargeTicks);
        double ratio = (double) chargeTicks / max;
        if (ratio >= 0.75) return 3;
        if (ratio >= 0.35) return 2;
        return 1;
    }
}
