package com.gravityfruit.entity;

import com.gravityfruit.config.GravityConfig;
import com.gravityfruit.network.EffectSyncS2CPacket;
import com.gravityfruit.particle.GravityParticles;
import com.gravityfruit.physics.GravityPhysicsSystem;
import com.gravityfruit.physics.PhysicsForceType;
import com.gravityfruit.util.WorldProtectionUtil;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.UUID;

public class MeteorEntity extends Entity {
    private static final TrackedData<Float> SCALE = DataTracker.registerData(MeteorEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private UUID ownerUuid;
    private float powerMultiplier = 1.0f;
    private int ageTicks = 0;

    public MeteorEntity(EntityType<? extends MeteorEntity> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    public void configure(UUID ownerUuid, float scale, float powerMultiplier) {
        this.ownerUuid = ownerUuid;
        this.dataTracker.set(SCALE, scale);
        this.powerMultiplier = powerMultiplier;
    }

    public float getScale() {
        return this.dataTracker.get(SCALE);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(SCALE, 3.5f);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            return;
        }
        ServerWorld world = (ServerWorld) this.getWorld();
        GravityConfig cfg = GravityConfig.get();
        ageTicks++;

        Vec3d vel = new Vec3d(0, -cfg.meteorSpeed, 0);
        this.setVelocity(vel);
        this.move(net.minecraft.entity.MovementType.SELF, vel);

        world.spawnParticles(ParticleTypes.FLAME, getX(), getY() + 1.0, getZ(), 14, 1.4, 1.4, 1.4, 0.08);
        world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 2.5, getZ(), 8, 1.6, 1.6, 1.6, 0.04);

        BlockPos below = getBlockPos().down();
        if (!world.getBlockState(below).isAir() || ageTicks > 240) {
            detonate(world);
            this.discard();
        }
    }

    private void detonate(ServerWorld world) {
        GravityConfig cfg = GravityConfig.get();
        Vec3d impactPos = this.getPos();
        double radius = cfg.meteorExplosionRadius * (0.8 + 0.2 * powerMultiplier);
        float damage = cfg.cMeteorBaseDamage * powerMultiplier;

        world.playSound(null, BlockPos.ofFloored(impactPos), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE, 3.5f, 0.5f);
        GravityParticles.spawnShockwave(world, impactPos, radius, true);
        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, impactPos.x, impactPos.y + 0.5, impactPos.z, 2, 0.5, 0.5, 0.5, 0.0);

        if (ownerUuid != null && world.getServer() != null) {
            ServerPlayerEntity owner = world.getServer().getPlayerManager().getPlayer(ownerUuid);
            if (owner != null) {
                GravityPhysicsSystem.applyForce(owner, impactPos, radius, PhysicsForceType.IMPACT, 1.8 * powerMultiplier, damage);
                for (ServerPlayerEntity p : world.getServer().getPlayerManager().getPlayerList()) {
                    if (p.squaredDistanceTo(impactPos) <= 64 * 64) {
                        EffectSyncS2CPacket.sendScreenShake(p, 0.85f * powerMultiplier, 28);
                    }
                }
            }
        }

        if (cfg.allowMeteorBlockDestruction) {
            int r = (int) Math.ceil(radius * 0.55);
            BlockPos center = BlockPos.ofFloored(impactPos);
            for (BlockPos pos : BlockPos.iterate(center.add(-r, -r, -r), center.add(r, r, r))) {
                if (pos.getSquaredDistance(center) <= r * r) {
                    BlockState state = world.getBlockState(pos);
                    if (WorldProtectionUtil.canDestroyBlock(world, pos, state)) {
                        world.breakBlock(pos, false);
                    }
                }
            }
        }
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        if (nbt.containsUuid("Owner")) ownerUuid = nbt.getUuid("Owner");
        if (nbt.contains("Power")) powerMultiplier = nbt.getFloat("Power");
        if (nbt.contains("Scale")) dataTracker.set(SCALE, nbt.getFloat("Scale"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        if (ownerUuid != null) nbt.putUuid("Owner", ownerUuid);
        nbt.putFloat("Power", powerMultiplier);
        nbt.putFloat("Scale", getScale());
    }
}
