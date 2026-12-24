package com.gravityfruit.ability;

import com.gravityfruit.config.GravityConfig;
import com.gravityfruit.entity.GravityFieldEntity;
import com.gravityfruit.entity.ModEntities;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

public class GravityFieldAbility {
    public static void execute(ServerPlayerEntity player) {
        GravityConfig cfg = GravityConfig.get();
        ServerWorld world = player.getServerWorld();
        HitResult hit = player.raycast(26.0, 1.0f, false);
        Vec3d pos = hit.getPos();

        GravityFieldEntity field = new GravityFieldEntity(ModEntities.GRAVITY_FIELD, world);
        field.setPosition(pos.x, pos.y, pos.z);
        field.configure(player.getUuid(), cfg.vFieldDurationTicks);
        world.spawnEntity(field);

        world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_RESPAWN_ANCHOR_SET_SPAWN, SoundCategory.PLAYERS, 1.3f, 0.65f);
    }
}
