package com.gravityfruit.network;

import com.gravityfruit.client.ScreenShakeManager;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;

public class EffectSyncS2CPacket {
    public static void sendScreenShake(ServerPlayerEntity player, float intensity, int durationTicks) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeFloat(intensity);
        buf.writeInt(durationTicks);
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, ModPackets.SCREEN_SHAKE_S2C, buf);
    }

    public static void registerClientReceiver() {
        ClientPlayNetworking.registerGlobalReceiver(ModPackets.SCREEN_SHAKE_S2C, (client, handler, buf, responseSender) -> {
            float intensity = buf.readFloat();
            int duration = buf.readInt();
            client.execute(() -> ScreenShakeManager.trigger(intensity, duration));
        });
    }
}
