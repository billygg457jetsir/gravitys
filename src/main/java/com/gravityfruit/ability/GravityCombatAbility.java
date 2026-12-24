package com.gravityfruit.ability;

import com.gravityfruit.animation.ComboTracker;
import com.gravityfruit.config.GravityConfig;
import com.gravityfruit.particle.GravityParticles;
import com.gravityfruit.physics.GravityPhysicsSystem;
import com.gravityfruit.physics.PhysicsForceType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

public class GravityCombatAbility {
    public static void execute(ServerPlayerEntity player) {
        GravityConfig cfg = GravityConfig.get();
        ServerWorld world = player.getServerWorld();
        int step = ComboTracker.nextComboStep(player.getUuid());

        Vec3d look = player.getRotationVec(1.0f).normalize();
        Vec3d strikeOrigin = player.getEyePos().add(look.multiply(2.4));

        float damage = cfg.m1BaseDamage * (1.0f + (step - 1) * 0.15f);
        PhysicsForceType forceType = switch (step) {
            case 2 -> PhysicsForceType.PULL;
            case 4 -> PhysicsForceType.CRUSH;
            default -> PhysicsForceType.PUSH;
        };

        GravityPhysicsSystem.applyForce(player, strikeOrigin, 3.2, forceType, 0.55 + step * 0.1, damage);
        GravityParticles.spawnVortex(world, strikeOrigin, 1.4, 10, 0.0);
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0f, 0.7f + step * 0.1f);
    }
}
