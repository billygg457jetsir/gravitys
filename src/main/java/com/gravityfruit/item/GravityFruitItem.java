package com.gravityfruit.item;

import com.gravityfruit.data.GravityPlayerData;
import com.gravityfruit.data.GravityStateManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class GravityFruitItem extends Item {
    public GravityFruitItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) {
            return TypedActionResult.success(stack);
        }

        ServerPlayerEntity serverPlayer = (ServerPlayerEntity) user;
        GravityStateManager manager = GravityStateManager.get(serverPlayer.getServer());
        GravityPlayerData data = manager.getOrCreate(serverPlayer.getUuid());

        if (data.hasFruit()) {
            serverPlayer.sendMessage(Text.translatable("message.gravityfruit.already_owned").formatted(Formatting.LIGHT_PURPLE), true);
            return TypedActionResult.fail(stack);
        }

        data.setHasFruit(true);
        data.setEnergy(data.getMaxEnergy());
        manager.markDirty();
        manager.syncToPlayer(serverPlayer);

        if (!serverPlayer.getAbilities().creativeMode) {
            stack.decrement(1);
        }

        world.playSound(null, serverPlayer.getBlockPos(), SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.PLAYERS, 0.9f, 0.6f);
        serverPlayer.sendMessage(Text.translatable("message.gravityfruit.acquired").formatted(Formatting.DARK_PURPLE, Formatting.BOLD), false);
        return TypedActionResult.consume(stack);
    }
}
