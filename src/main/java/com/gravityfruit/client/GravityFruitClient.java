package com.gravityfruit.client;

import com.gravityfruit.ability.AbilityType;
import com.gravityfruit.entity.ModEntities;
import com.gravityfruit.hud.GravityHudOverlay;
import com.gravityfruit.network.AbilityUseC2SPacket;
import com.gravityfruit.network.EffectSyncS2CPacket;
import com.gravityfruit.network.SyncPlayerStateS2CPacket;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.EmptyEntityRenderer;

public class GravityFruitClient implements ClientModInitializer {
    private boolean wasCPressed = false;
    private boolean wasAttackPressed = false;

    @Override
    public void onInitializeClient() {
        KeyBindings.register();
        GravityHudOverlay.register();
        SyncPlayerStateS2CPacket.registerClientReceiver();
        EffectSyncS2CPacket.registerClientReceiver();

        EntityRendererRegistry.register(ModEntities.METEOR, MeteorEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.GRAVITY_FIELD, EmptyEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.BLACK_HOLE, EmptyEntityRenderer::new);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ScreenShakeManager.tick();
            if (client.player == null || !ClientGravityState.hasFruit()) {
                return;
            }

            if (KeyBindings.KEY_Z.wasPressed()) AbilityUseC2SPacket.send(AbilityType.Z);
            if (KeyBindings.KEY_X.wasPressed()) AbilityUseC2SPacket.send(AbilityType.X);
            if (KeyBindings.KEY_V.wasPressed()) AbilityUseC2SPacket.send(AbilityType.V);
            if (KeyBindings.KEY_F.wasPressed()) AbilityUseC2SPacket.send(AbilityType.F);

            boolean cPressed = KeyBindings.KEY_C.isPressed();
            if (cPressed && !wasCPressed) {
                AbilityUseC2SPacket.send(AbilityType.C);
            } else if (!cPressed && wasCPressed && ClientGravityState.isChargingMeteor()) {
                AbilityUseC2SPacket.sendMeteorRelease();
            }
            wasCPressed = cPressed;

            boolean attackPressed = client.options.attackKey.isPressed();
            if (attackPressed && !wasAttackPressed && client.player.getMainHandStack().isEmpty()) {
                AbilityUseC2SPacket.send(AbilityType.M1);
            }
            wasAttackPressed = attackPressed;
        });
    }
}
