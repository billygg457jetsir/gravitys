package com.gravityfruit.ability;

import com.gravityfruit.config.GravityConfig;
import com.gravityfruit.particle.GravityEffectRenderer;
import com.gravityfruit.particle.GravityParticles;
import com.gravityfruit.physics.GravityPhysicsSystem;
import com.gravityfruit.physics.PhysicsForceType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

public class GravityPullAbility {
    public static void execute(ServerPlayerEntity player) {
        GravityConfig cfg = GravityConfig.get();
        ServerWorld world = player.getServerWorld();
        Vec3d origin = player.getPos().add(0, 1.0, 0);

        GravityEffectRenderer.renderPullEffect(world, origin, cfg.zPullRadius);
        GravityPhysicsSystem.applyForce(player, origin, cfg.zPullRadius, PhysicsForceType.PULL, 0.95, cfg.zPullDamage);
        GravityParticles.spawnShockwave(world, origin, 3.0, false);
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.2f, 0.55f);
    }
}
