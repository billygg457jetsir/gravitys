package com.gravityfruit.entity;

import com.gravityfruit.config.GravityConfig;
import com.gravityfruit.particle.GravityEffectRenderer;
import com.gravityfruit.particle.GravityParticles;
import com.gravityfruit.physics.GravityPhysicsSystem;
import com.gravityfruit.physics.PhysicsForceType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

import java.util.UUID;

public class BlackHoleEntity extends Entity {
    private UUID ownerUuid;
    private int remainingTicks = 90;
    private int tickCount = 0;

    public BlackHoleEntity(EntityType<? extends BlackHoleEntity> type, World world) {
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
        tickCount++;

        GravityEffectRenderer.renderBlackHoleEffect(world, this.getPos(), cfg.fBlackHoleRadius, tickCount);

        if (ownerUuid != null && world.getServer() != null) {
            ServerPlayerEntity owner = world.getServer().getPlayerManager().getPlayer(ownerUuid);
            if (owner != null && tickCount % 2 == 0) {
                GravityPhysicsSystem.applyForce(owner, this.getPos(), cfg.fBlackHoleRadius,
                    PhysicsForceType.BLACK_HOLE, 0.75, 0.0f);
            }

            if (--remainingTicks <= 0) {
                if (owner != null) {
                    GravityPhysicsSystem.applyForce(owner, this.getPos(), cfg.fBlackHoleRadius * 0.85,
                        PhysicsForceType.IMPACT, 1.9, cfg.fBlackHoleFinishDamage);
                }
                world.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE, 2.5f, 0.4f);
                GravityParticles.spawnShockwave(world, this.getPos(), cfg.fBlackHoleRadius * 0.85, false);
                this.discard();
            }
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
