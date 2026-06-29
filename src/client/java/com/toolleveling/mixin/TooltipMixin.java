package com.toolleveling.mixin;

import com.toolleveling.RainbowAnimator;
import com.toolleveling.ToolConfig;
import com.toolleveling.ToolLevelingMod;
import com.toolleveling.ToolXpHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ItemStack.class)
public class TooltipMixin {

    private static final int BAR_LENGTH = 10;
    private static final ChatFormatting[] RAINBOW = {
        ChatFormatting.RED, ChatFormatting.GOLD, ChatFormatting.YELLOW,
        ChatFormatting.GREEN, ChatFormatting.AQUA, ChatFormatting.LIGHT_PURPLE
    };

    @Inject(method = "getTooltipLines", at = @At("RETURN"))
    private void appendToolLevelTooltip(Item.TooltipContext context, Player player, TooltipFlag type, CallbackInfoReturnable<List<Component>> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if (!ToolLevelingMod.isSupportedTool(stack)) return;

        CustomData comp = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag nbt = comp != null ? comp.copyTag() : new CompoundTag();
        int level = nbt.getInt("ToolLevel").orElse(0);
        int xp = nbt.getInt("ToolXP").orElse(0);
        int maxLevel = ToolConfig.get().maxLevel;
        int xpNeeded = ToolXpHelper.getXpForNextLevel(level);
        int speedPct = Math.round(ToolConfig.get().getSpeedBonusForLevel(level) * 100.0f);
        int durBonus = level * ToolConfig.get().durabilityBonusPerLevel
                + (level >= maxLevel ? ToolConfig.get().level10BonusDurability : 0);

        List<Component> tooltip = cir.getReturnValue();
        tooltip.add(Component.empty());

        long window = Minecraft.getInstance().getWindow().handle();
        boolean isShiftHeld = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SHIFT) == 1
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == 1;

        if (!isShiftHeld) {
            if (level >= maxLevel) {
                tooltip.add(buildAnimatedRainbow("  ✦ MAX LEVEL ✦  "));
            } else {
                tooltip.add(buildLevelLine(level, maxLevel));
                tooltip.add(buildProgressBar(xp, xpNeeded));
            }
            tooltip.add(Component.literal(" Hold ").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal("SHIFT").withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD))
                    .append(Component.literal(" for details").withStyle(ChatFormatting.GRAY)));
            return;
        }

        if (level >= maxLevel) {
            tooltip.add(buildAnimatedRainbow("  ✦ MAX LEVEL ✦  "));
        } else {
            tooltip.add(buildLevelLine(level, maxLevel));
            tooltip.add(buildProgressBar(xp, xpNeeded));
            tooltip.add(Component.literal("   " + xp + " / " + xpNeeded + " XP").withStyle(ChatFormatting.GRAY));
        }

        if (level > 0) {
            tooltip.add(Component.empty());
            tooltip.add(Component.literal("Mining Speed  ").withStyle(ChatFormatting.WHITE)
                    .append(Component.literal("+" + speedPct + "%").withStyle(ChatFormatting.GREEN)));
            tooltip.add(Component.literal("Durability    ").withStyle(ChatFormatting.WHITE)
                    .append(Component.literal("+" + durBonus).withStyle(ChatFormatting.AQUA)));
        }
    }

    private static Component buildLevelLine(int level, int maxLevel) {
        return Component.literal(" Level ").withStyle(ChatFormatting.WHITE)
                .append(Component.literal(String.valueOf(level)).withStyle(ChatFormatting.YELLOW))
                .append(Component.literal("  /  " + maxLevel).withStyle(ChatFormatting.GRAY));
    }

    private static MutableComponent buildAnimatedRainbow(String text) {
        int offset = RainbowAnimator.tick / 8 % RAINBOW.length;
        MutableComponent result = Component.literal("");
        for (int i = 0; i < text.length(); i++) {
            result.append(Component.literal(String.valueOf(text.charAt(i))).withStyle(RAINBOW[(i + offset) % RAINBOW.length]));
        }
        return result;
    }

    private static MutableComponent buildProgressBar(int xp, int xpNeeded) {
        int filled = xpNeeded > 0 ? (int) Math.round((double) xp / xpNeeded * 10.0) : 10;
        filled = Math.min(filled, 10);
        MutableComponent bar = Component.literal(" [").withStyle(ChatFormatting.GRAY);
        for (int i = 0; i < 10; i++) {
            bar.append(Component.literal("■").withStyle(i < filled ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        }
        bar.append(Component.literal("]").withStyle(ChatFormatting.GRAY));
        return bar;
    }
}
