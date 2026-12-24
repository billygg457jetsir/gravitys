package com.gravityfruit.util;

import com.gravityfruit.config.GravityConfig;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class WorldProtectionUtil {
    public static boolean canDestroyBlock(ServerWorld world, BlockPos pos, BlockState state) {
        GravityConfig cfg = GravityConfig.get();
        if (!cfg.allowMeteorBlockDestruction) {
            return false;
        }
        if (state.getHardness(world, pos) < 0) {
            return false;
        }
        BlockPos spawn = world.getSpawnPos();
        if (pos.getSquaredDistance(spawn.getX(), pos.getY(), spawn.getZ()) < cfg.spawnProtectionRadius * cfg.spawnProtectionRadius) {
            return false;
        }
        Identifier id = Registries.BLOCK.getId(state.getBlock());
        return cfg.allowedBreakableBlocks.contains(id.toString());
    }
}
