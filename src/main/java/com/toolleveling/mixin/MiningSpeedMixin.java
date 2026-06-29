package com.toolleveling.mixin;

import com.toolleveling.ToolConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class MiningSpeedMixin {

    private static final Identifier MODIFIER_ID = Identifier.fromNamespaceAndPath("toolleveling", "mining_speed_bonus");

    @Inject(method = "tick", at = @At("HEAD"))
    private void applyBlockBreakSpeedAttribute(CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (player.level().isClientSide()) return;

        AttributeInstance attr = player.getAttribute(Attributes.BLOCK_BREAK_SPEED);
        if (attr == null) return;

        attr.removeModifier(MODIFIER_ID);

        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty()) return;

        var item = stack.getItem();
        if (!stack.has(DataComponents.TOOL) && !(item instanceof ShearsItem)) return;

        CustomData comp = stack.get(DataComponents.CUSTOM_DATA);
        if (comp == null) return;

        int level = comp.copyTag().getInt("ToolLevel").orElse(0);
        if (level <= 0) return;

        float bonus = ToolConfig.get().getSpeedBonusForLevel(level);
        attr.addOrUpdateTransientModifier(new AttributeModifier(MODIFIER_ID, bonus, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }
}
