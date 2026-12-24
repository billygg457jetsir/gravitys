package com.gravityfruit;

import com.gravityfruit.config.GravityConfig;
import com.gravityfruit.data.GravityStateManager;
import com.gravityfruit.entity.ModEntities;
import com.gravityfruit.item.ModItems;
import com.gravityfruit.network.ModPackets;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GravityFruitMod implements ModInitializer {
    public static final String MOD_ID = "gravityfruit";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        GravityConfig.load();
        ModItems.register();
        ModEntities.register();
        ModPackets.registerServerReceivers();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.player;
            GravityStateManager.get(server).syncToPlayer(player);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            GravityStateManager stateManager = GravityStateManager.get(server);
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                stateManager.tickPlayer(player);
            }
        });

        LOGGER.info("Gravity Fruit Mod initialized.");
    }
}
