package com.toolleveling;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public class ToolXpHelper {

    public static CompoundTag getNbt(ItemStack stack) {
        CustomData comp = stack.get(DataComponents.CUSTOM_DATA);
        return comp != null ? comp.copyTag() : new CompoundTag();
    }

    public static void setNbt(ItemStack stack, CompoundTag nbt) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(nbt));
    }

    public static int getXp(ItemStack stack) {
        return getNbt(stack).getInt("ToolXP").orElse(0);
    }

    public static int getLevel(ItemStack stack) {
        return getNbt(stack).getInt("ToolLevel").orElse(0);
    }

    public static int getXpForNextLevel(int level) {
        return ToolConfig.get().getXpForLevel(level);
    }

    public static boolean addXp(ItemStack stack, int amount) {
        int currentLevel = getLevel(stack);
        if (currentLevel >= ToolConfig.get().maxLevel) {
            return false;
        }
        CompoundTag nbt = getNbt(stack);
        int currentXp = nbt.getInt("ToolXP").orElse(0) + amount;
        int xpNeeded = getXpForNextLevel(currentLevel);
        if (currentXp >= xpNeeded) {
            nbt.putInt("ToolLevel", currentLevel + 1);
            nbt.putInt("ToolXP", currentXp - xpNeeded);
        } else {
            nbt.putInt("ToolXP", currentXp);
        }
        setNbt(stack, nbt);
        return currentXp >= xpNeeded;
    }

    public static void setLevel(ItemStack stack, int level) {
        CompoundTag nbt = getNbt(stack);
        nbt.putInt("ToolLevel", level);
        nbt.putInt("ToolXP", 0);
        setNbt(stack, nbt);
    }

    public static void resetNbt(ItemStack stack) {
        setLevel(stack, 0);
    }

    public static int getDurBonus(ItemStack stack) {
        int level = getLevel(stack);
        int bonus = level * ToolConfig.get().durabilityBonusPerLevel;
        if (level >= ToolConfig.get().maxLevel) {
            bonus += ToolConfig.get().level10BonusDurability;
        }
        return bonus;
    }
}
