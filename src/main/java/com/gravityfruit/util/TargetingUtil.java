package com.gravityfruit.util;

import com.gravityfruit.config.GravityConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TargetingUtil {
    public static List<LivingEntity> findTargets(ServerPlayerEntity source, Vec3d center, double radius, boolean includeSelf) {
        GravityConfig cfg = GravityConfig.get();
        Box box = new Box(center.subtract(radius, radius, radius), center.add(radius, radius, radius));
        return source.getServerWorld().getEntitiesByClass(LivingEntity.class, box, entity -> {
            if (!entity.isAlive() || entity.isSpectator()) {
                return false;
            }
            if (entity == source && !includeSelf) {
                return false;
            }
            if (entity instanceof PlayerEntity && !cfg.allowPvp && entity != source) {
                return false;
            }
            return entity.getPos().squaredDistanceTo(center) <= radius * radius;
        }).stream()
            .sorted(Comparator.comparingDouble(e -> e.getPos().squaredDistanceTo(center)))
            .limit(cfg.maxTargetsPerAbility)
            .collect(Collectors.toList());
    }

    public static boolean isTeammate(Entity source, Entity target) {
        if (source == target) return true;
        return source.getScoreboardTeam() != null && source.getScoreboardTeam().isEqual(target.getScoreboardTeam());
    }
}
