package com.gravityfruit.entity;

import com.gravityfruit.config.GravityConfig;
import com.gravityfruit.particle.GravityParticles;
import com.gravityfruit.physics.GravityPhysicsSystem;
import com.gravityfruit.physics.PhysicsForceType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import java.util.UUID;

public class GravityFieldEntity extends Entity {
    private UUID ownerUuid;
    private int remainingTicks = 120;

    public GravityFieldEntity(EntityType<? extends GravityFieldEntity> type, World world) {
        super(type, world);
    }

    public void configure(UUID ownerUuid, int durationTicks) {
        this.ownerUuid = ownerUuid;
        this.remainingTicks = durationTicks;
    }

    @Override
    protected void initDataTracker() {}

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;

        ServerWorld world = (ServerWorld) this.getWorld();
        GravityConfig cfg = GravityConfig.get();
        GravityParticles.spawnVortex(world, this.getPos(), cfg.vFieldRadius * 0.7, 18, 0.15);

        if (ownerUuid != null && world.getServer() != null) {
            ServerPlayerEntity owner = world.getServer().getPlayerManager().getPlayer(ownerUuid);
            if (owner != null && remainingTicks % 4 == 0) {
                GravityPhysicsSystem.applyForce(owner, this.getPos(), cfg.vFieldRadius,
                    PhysicsForceType.GRAVITY_FIELD, 0.55, cfg.vFieldTickDamage);
            }
        }

        if (--remainingTicks <= 0) {
            this.discard();
        }
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        if (nbt.containsUuid("Owner")) ownerUuid = nbt.getUuid("Owner");
        remainingTicks = nbt.getInt("RemainingTicks");
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        if (ownerUuid != null) nbt.putUuid("Owner", ownerUuid);
        nbt.putInt("RemainingTicks", remainingTicks);
    }
}
