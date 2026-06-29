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
public class EnchantGlintMixin {

    @Inject(method = "hasFoil", at = @At("RETURN"), cancellable = true)
    private void forceGlintAtMaxLevel(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) return;
        ItemStack stack = (ItemStack) (Object) this;
        if (!ToolLevelingMod.isSupportedTool(stack)) return;
        CustomData comp = stack.get(DataComponents.CUSTOM_DATA);
        if (comp == null) return;
        if (comp.copyTag().getInt("ToolLevel").orElse(0) >= ToolConfig.get().maxLevel) {
            cir.setReturnValue(true);
        }
    }
}
