package com.gravityfruit.ability;

import com.gravityfruit.config.GravityConfig;
import com.gravityfruit.particle.GravityEffectRenderer;
import com.gravityfruit.physics.GravityPhysicsSystem;
import com.gravityfruit.physics.PhysicsForceType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

public class GravityPushAbility {
    public static void execute(ServerPlayerEntity player) {
        GravityConfig cfg = GravityConfig.get();
        ServerWorld world = player.getServerWorld();
        Vec3d look = player.getRotationVec(1.0f).normalize();
        Vec3d origin = player.getPos().add(look.multiply(3.0)).add(0, 1.0, 0);

        GravityEffectRenderer.renderPushEffect(world, player.getPos().add(0, 1.0, 0), look);
        GravityPhysicsSystem.applyForce(player, origin, cfg.xPushRadius, PhysicsForceType.PUSH, 1.65, cfg.xPushDamage);
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.1f, 1.35f);
    }
}
