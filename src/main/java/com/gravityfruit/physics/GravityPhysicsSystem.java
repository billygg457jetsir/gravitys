package com.gravityfruit.physics;

import com.gravityfruit.config.GravityConfig;
import com.gravityfruit.util.TargetingUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public class GravityPhysicsSystem {
    private static final double MAX_VELOCITY = 2.6;

    public static void applyForce(ServerPlayerEntity source, Vec3d origin, double radius, PhysicsForceType type, double strength, float damage) {
        GravityConfig cfg = GravityConfig.get();
        List<LivingEntity> targets = TargetingUtil.findTargets(source, origin, radius, false);

        for (LivingEntity target : targets) {
            if (TargetingUtil.isTeammate(source, target) && !cfg.allowPvp) {
                continue;
            }

            Vec3d delta = origin.subtract(target.getPos());
            double dist = Math.max(0.5, delta.length());
            double falloff = MathHelper.clamp(1.0 - (dist / (radius + 0.01)), 0.15, 1.0);
            Vec3d dir = delta.normalize();
            Vec3d vel = target.getVelocity();

            switch (type) {
                case PULL -> vel = vel.add(dir.multiply(strength * falloff));
                case PUSH -> vel = vel.subtract(dir.multiply(strength * falloff)).add(0, 0.18 * falloff, 0);
                case LIFT -> vel = new Vec3d(vel.x * 0.7, Math.min(1.4, vel.y + strength * falloff), vel.z * 0.7);
                case CRUSH -> vel = new Vec3d(vel.x * 0.5, Math.max(-2.2, vel.y - strength * falloff), vel.z * 0.5);
                case GRAVITY_FIELD -> vel = new Vec3d(vel.x * 0.55 + dir.x * 0.12, Math.max(-1.6, vel.y - 0.35 * falloff), vel.z * 0.55 + dir.z * 0.12);
                case BLACK_HOLE -> {
                    double pullFactor = strength * (1.0 + (1.0 - falloff) * 1.8);
                    vel = vel.add(dir.multiply(pullFactor));
                }
                case IMPACT -> vel = vel.subtract(dir.multiply(strength * falloff)).add(0, 0.45 * falloff, 0);
            }

            double clampedX = MathHelper.clamp(vel.x, -MAX_VELOCITY, MAX_VELOCITY);
            double clampedY = MathHelper.clamp(vel.y, -MAX_VELOCITY, MAX_VELOCITY);
            double clampedZ = MathHelper.clamp(vel.z, -MAX_VELOCITY, MAX_VELOCITY);
            target.setVelocity(clampedX, clampedY, clampedZ);
            target.velocityModified = true;

            if (damage > 0.0f) {
                target.damage(source.getDamageSources().playerAttack(source), damage * (float) falloff);
            }
        }
    }
}
