package com.toolleveling;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class LevelUpHelper {

    public static void notifyLevelUp(ServerPlayer player, ItemStack stack, Level level) {
        int newLevel = ToolXpHelper.getLevel(stack);
        boolean isMax = newLevel >= ToolConfig.get().maxLevel;

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                isMax ? SoundEvents.PLAYER_LEVELUP : SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.PLAYERS, 1.0f, isMax ? 1.0f : 1.2f);

        if (isMax) {
            player.sendSystemMessage(Component.literal("✦ ")
                    .withStyle(ChatFormatting.GOLD)
                    .append(Component.literal(stack.getHoverName().getString()).withStyle(ChatFormatting.AQUA))
                    .append(Component.literal(" has reached ").withStyle(ChatFormatting.YELLOW))
                    .append(Component.literal("MAX LEVEL").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                    .append(Component.literal("! ✦").withStyle(ChatFormatting.GOLD)));
        } else {
            player.sendOverlayMessage(Component.literal("▲ ")
                    .withStyle(ChatFormatting.GREEN)
                    .append(Component.literal(stack.getHoverName().getString()).withStyle(ChatFormatting.YELLOW))
                    .append(Component.literal(" → Level ").withStyle(ChatFormatting.WHITE))
                    .append(Component.literal(String.valueOf(newLevel)).withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)));
        }
    }
}
