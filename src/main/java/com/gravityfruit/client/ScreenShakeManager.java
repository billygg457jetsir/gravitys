package com.gravityfruit.client;

public class ScreenShakeManager {
    private static float intensity = 0.0f;
    private static int remainingTicks = 0;

    public static void trigger(float shakeIntensity, int ticks) {
        intensity = Math.max(intensity, shakeIntensity);
        remainingTicks = Math.max(remainingTicks, ticks);
    }

    public static void tick() {
        if (remainingTicks > 0) {
            remainingTicks--;
            if (remainingTicks == 0) {
                intensity = 0.0f;
            }
        }
    }

    public static float getCurrentOffset(float tickDelta) {
        if (remainingTicks <= 0) return 0.0f;
        return (float) (Math.sin((remainingTicks + tickDelta) * 1.9) * intensity * 0.12);
    }
}
