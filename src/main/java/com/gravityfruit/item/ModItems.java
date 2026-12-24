package com.gravityfruit.item;

import com.gravityfruit.GravityFruitMod;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class ModItems {
    public static final Item GRAVITY_FRUIT = Registry.register(
        Registries.ITEM,
        new Identifier(GravityFruitMod.MOD_ID, "gravity_fruit"),
        new GravityFruitItem(new FabricItemSettings().maxCount(1).rarity(Rarity.EPIC))
    );

    public static void register() {
        GravityFruitMod.LOGGER.info("Registered Gravity Fruit items.");
    }
}
