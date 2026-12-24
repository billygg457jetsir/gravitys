package com.gravityfruit.particle;

import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public class GravityParticles {
    public static void spawnVortex(ServerWorld world, Vec3d center, double radius, int points, double yOffset) {
        for (int i = 0; i < points; i++) {
            double angle = (2.0 * Math.PI * i) / points;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL, x, center.y + yOffset, z, 1, 0, 0.05, 0, 0.02);
        }
    }

    public static void spawnShockwave(ServerWorld world, Vec3d center, double radius, boolean fiery) {
        int points = Math.min(48, (int) (radius * 6));
        for (int i = 0; i < points; i++) {
            double angle = (2.0 * Math.PI * i) / points;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            if (fiery) {
                world.spawnParticles(ParticleTypes.FLAME, x, center.y + 0.2, z, 1, 0, 0.15, 0, 0.04);
                world.spawnParticles(ParticleTypes.LARGE_SMOKE, x, center.y + 0.4, z, 1, 0, 0.2, 0, 0.03);
            } else {
                world.spawnParticles(ParticleTypes.DRAGON_BREATH, x, center.y + 0.2, z, 1, 0, 0.08, 0, 0.02);
            }
        }
    }
}
