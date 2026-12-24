package com.gravityfruit.entity;

import com.gravityfruit.GravityFruitMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<MeteorEntity> METEOR = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(GravityFruitMod.MOD_ID, "meteor"),
        FabricEntityTypeBuilder.<MeteorEntity>create(SpawnGroup.MISC, MeteorEntity::new)
            .dimensions(EntityDimensions.fixed(3.0f, 3.0f))
            .trackRangeBlocks(128)
            .trackedUpdateRate(2)
            .build()
    );

    public static final EntityType<GravityFieldEntity> GRAVITY_FIELD = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(GravityFruitMod.MOD_ID, "gravity_field"),
        FabricEntityTypeBuilder.<GravityFieldEntity>create(SpawnGroup.MISC, GravityFieldEntity::new)
            .dimensions(EntityDimensions.fixed(1.0f, 1.0f))
            .trackRangeBlocks(96)
            .trackedUpdateRate(5)
            .build()
    );

    public static final EntityType<BlackHoleEntity> BLACK_HOLE = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(GravityFruitMod.MOD_ID, "black_hole"),
        FabricEntityTypeBuilder.<BlackHoleEntity>create(SpawnGroup.MISC, BlackHoleEntity::new)
            .dimensions(EntityDimensions.fixed(1.5f, 1.5f))
            .trackRangeBlocks(128)
            .trackedUpdateRate(2)
            .build()
    );

    public static void register() {
        GravityFruitMod.LOGGER.info("Registered Gravity Fruit entities.");
    }
}
