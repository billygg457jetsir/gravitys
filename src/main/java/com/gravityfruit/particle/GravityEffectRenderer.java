package com.gravityfruit.particle;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public class GravityEffectRenderer {
    public static void renderPullEffect(ServerWorld world, Vec3d origin, double radius) {
        GravityParticles.spawnVortex(world, origin, radius * 0.65, 20, 1.0);
        GravityParticles.spawnVortex(world, origin, radius * 0.3, 12, 1.2);
    }

    public static void renderPushEffect(ServerWorld world, Vec3d origin, Vec3d lookDir) {
        Vec3d front = origin.add(lookDir.multiply(3.5));
        GravityParticles.spawnShockwave(world, front, 3.2, false);
    }

    public static void renderBlackHoleEffect(ServerWorld world, Vec3d center, double radius, int tick) {
        double ringRadius = 1.2 + ((tick % 12) / 12.0) * (radius * 0.4);
        GravityParticles.spawnVortex(world, center, ringRadius, 24, 0.2);
    }
}
