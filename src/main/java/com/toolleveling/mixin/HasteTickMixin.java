package com.toolleveling.mixin;

import com.toolleveling.ToolConfig;
import com.toolleveling.ToolXpHelper;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class HasteTickMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void onTick(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty() || !stack.has(DataComponents.TOOL)) return;
        int level = ToolXpHelper.getLevel(stack);
        if (level < ToolConfig.get().maxLevel) return;
        MobEffectInstance current = player.getEffect(MobEffects.HASTE);
        if (current == null || current.getDuration() < 40) {
            player.addEffect(new MobEffectInstance(MobEffects.HASTE, 80, 1, false, false, true));
        }
    }
}
