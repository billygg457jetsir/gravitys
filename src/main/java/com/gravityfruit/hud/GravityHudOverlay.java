package com.gravityfruit.hud;

import com.gravityfruit.ability.AbilityType;
import com.gravityfruit.client.ClientGravityState;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class GravityHudOverlay {
    public static void register() {
        HudRenderCallback.EVENT.register((DrawContext context, float tickDelta) -> {
            if (!ClientGravityState.hasFruit()) {
                return;
            }
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) {
                return;
            }

            int x = 10;
            int y = client.getWindow().getScaledHeight() - 96;

            context.fill(x - 4, y - 4, x + 156, y + 84, 0x90180929);
            context.drawTextWithShadow(client.textRenderer, "Gravity Fruit", x, y, 0xC084FC);

            double ratio = Math.max(0.0, Math.min(1.0, ClientGravityState.getEnergy() / Math.max(1.0, ClientGravityState.getMaxEnergy())));
            context.fill(x, y + 12, x + 146, y + 20, 0xFF2E1065);
            context.fill(x, y + 12, x + (int) (146 * ratio), y + 20, 0xFF9333EA);

            int row = 0;
            for (AbilityType type : new AbilityType[]{AbilityType.Z, AbilityType.X, AbilityType.C, AbilityType.V, AbilityType.F}) {
                double cd = ClientGravityState.getRemainingCooldownSeconds(type);
                String label = cd > 0.05 ? String.format("[%s] %.1fs", type.getKeyLabel(), cd) : String.format("[%s] %s", type.getKeyLabel(), type.getDisplayName());
                int color = cd > 0.05 ? 0x9CA3AF : 0xE9D5FF;
                context.drawTextWithShadow(client.textRenderer, label, x, y + 25 + row * 10, color);
                row++;
            }

            if (ClientGravityState.isChargingMeteor()) {
                int level = ClientGravityState.getMeteorChargeLevel();
                String chargeText = "METEOR CHARGE LV." + level;
                context.drawTextWithShadow(client.textRenderer, chargeText, x, y - 16, 0xFB923C);
            }
        });
    }
}
