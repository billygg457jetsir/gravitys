package com.gravityfruit.ability;

import com.gravityfruit.config.GravityConfig;
import com.gravityfruit.entity.BlackHoleEntity;
import com.gravityfruit.entity.ModEntities;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

public class BlackHoleAbility {
    public static void execute(ServerPlayerEntity player) {
        GravityConfig cfg = GravityConfig.get();
        ServerWorld world = player.getServerWorld();
        HitResult hit = player.raycast(24.0, 1.0f, false);
        Vec3d pos = hit.getPos().add(0, 1.5, 0);

        BlackHoleEntity hole = new BlackHoleEntity(ModEntities.BLACK_HOLE, world);
        hole.setPosition(pos.x, pos.y, pos.z);
        hole.configure(player.getUuid(), cfg.fBlackHoleDurationTicks);
        world.spawnEntity(hole);

        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.PLAYERS, 1.1f, 0.45f);
    }
}
