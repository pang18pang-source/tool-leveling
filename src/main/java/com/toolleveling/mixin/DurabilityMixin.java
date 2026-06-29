package com.toolleveling.mixin;

import com.toolleveling.ToolConfig;
import com.toolleveling.ToolLevelingMod;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class DurabilityMixin {

    @Inject(method = "getMaxDamage", at = @At("RETURN"), cancellable = true)
    private void boostMaxDurability(CallbackInfoReturnable<Integer> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if (!ToolLevelingMod.isSupportedTool(stack)) return;
        CustomData comp = stack.get(DataComponents.CUSTOM_DATA);
        if (comp == null) return;
        int level = comp.copyTag().getInt("ToolLevel").orElse(0);
        if (level <= 0) return;
        int bonus = level * ToolConfig.get().durabilityBonusPerLevel;
        if (level >= ToolConfig.get().maxLevel) {
            bonus += ToolConfig.get().level10BonusDurability;
        }
        cir.setReturnValue(cir.getReturnValue() + bonus);
    }
}
