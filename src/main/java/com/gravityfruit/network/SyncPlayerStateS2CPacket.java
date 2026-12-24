package com.gravityfruit.network;

import com.gravityfruit.ability.AbilityType;
import com.gravityfruit.client.ClientGravityState;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.EnumMap;
import java.util.Map;

public class SyncPlayerStateS2CPacket {
    public static void send(ServerPlayerEntity player, boolean hasFruit, double energy, double maxEnergy,
                            boolean chargingMeteor, int chargeTicks, Map<AbilityType, Long> cooldowns) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(hasFruit);
        buf.writeDouble(energy);
        buf.writeDouble(maxEnergy);
        buf.writeBoolean(chargingMeteor);
        buf.writeInt(chargeTicks);
        for (AbilityType type : AbilityType.values()) {
            buf.writeLong(cooldowns.getOrDefault(type, 0L));
        }
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, ModPackets.SYNC_STATE_S2C, buf);
    }

    public static void registerClientReceiver() {
        ClientPlayNetworking.registerGlobalReceiver(ModPackets.SYNC_STATE_S2C, (client, handler, buf, responseSender) -> {
            boolean hasFruit = buf.readBoolean();
            double energy = buf.readDouble();
            double maxEnergy = buf.readDouble();
            boolean chargingMeteor = buf.readBoolean();
            int chargeTicks = buf.readInt();
            Map<AbilityType, Long> cds = new EnumMap<>(AbilityType.class);
            for (AbilityType type : AbilityType.values()) {
                cds.put(type, buf.readLong());
            }
            client.execute(() -> ClientGravityState.update(hasFruit, energy, maxEnergy, chargingMeteor, chargeTicks, cds));
        });
    }
}
