package com.gravityfruit.network;

import com.gravityfruit.ability.AbilityType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;

public class AbilityUseC2SPacket {
    public static void send(AbilityType type) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(type.name());
        ClientPlayNetworking.send(ModPackets.ABILITY_USE_C2S, buf);
    }

    public static void sendMeteorRelease() {
        PacketByteBuf buf = PacketByteBufs.create();
        ClientPlayNetworking.send(ModPackets.METEOR_RELEASE_C2S, buf);
    }
}
