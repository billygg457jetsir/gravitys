package com.gravityfruit.network;

import com.gravityfruit.GravityFruitMod;
import com.gravityfruit.ability.AbilityManager;
import com.gravityfruit.ability.AbilityType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;

public class ModPackets {
    public static final Identifier ABILITY_USE_C2S = new Identifier(GravityFruitMod.MOD_ID, "ability_use_c2s");
    public static final Identifier METEOR_RELEASE_C2S = new Identifier(GravityFruitMod.MOD_ID, "meteor_release_c2s");
    public static final Identifier SYNC_STATE_S2C = new Identifier(GravityFruitMod.MOD_ID, "sync_state_s2c");
    public static final Identifier SCREEN_SHAKE_S2C = new Identifier(GravityFruitMod.MOD_ID, "screen_shake_s2c");

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(ABILITY_USE_C2S, (server, player, handler, buf, responseSender) -> {
            String name = buf.readString();
            server.execute(() -> {
                try {
                    AbilityType type = AbilityType.valueOf(name);
                    AbilityManager.handleAbilityRequest(player, type);
                } catch (IllegalArgumentException ignored) {
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(METEOR_RELEASE_C2S, (server, player, handler, buf, responseSender) -> {
            server.execute(() -> AbilityManager.handleMeteorRelease(player));
        });
    }
}
