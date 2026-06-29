package com.toolleveling.mixin;

import com.toolleveling.RainbowAnimator;
import com.toolleveling.ToolConfig;
import com.toolleveling.ToolLevelingMod;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class RainbowNameMixin {

    private static final ChatFormatting[] RAINBOW = {
        ChatFormatting.RED, ChatFormatting.GOLD, ChatFormatting.YELLOW,
        ChatFormatting.GREEN, ChatFormatting.AQUA, ChatFormatting.LIGHT_PURPLE
    };

    @Inject(method = "getHoverName", at = @At("RETURN"), cancellable = true)
    private void rainbowName(CallbackInfoReturnable<Component> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if (!ToolLevelingMod.isSupportedTool(stack)) return;
        CustomData comp = stack.get(DataComponents.CUSTOM_DATA);
        if (comp == null) return;
        if (comp.copyTag().getInt("ToolLevel").orElse(0) < ToolConfig.get().maxLevel) return;
        String name = cir.getReturnValue().getString();
        int offset = RainbowAnimator.tick / 8 % RAINBOW.length;
        MutableComponent rainbow = Component.literal("");
        rainbow.append(Component.literal("★ ").withStyle(RAINBOW[offset % RAINBOW.length]));
        for (int i = 0; i < name.length(); i++) {
            rainbow.append(Component.literal(String.valueOf(name.charAt(i))).withStyle(RAINBOW[(i + offset) % RAINBOW.length]));
        }
        cir.setReturnValue(rainbow);
    }
}
