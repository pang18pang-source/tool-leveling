package com.toolleveling.mixin;

import com.toolleveling.LevelUpHelper;
import com.toolleveling.ToolXpHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BrushItem.class)
public class BrushXpMixin {

    @Inject(method = "onUseTick", at = @At("TAIL"))
    private void onBrushTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseTicks, CallbackInfo ci) {
        if (level.isClientSide()) return;
        if (!(entity instanceof Player player)) return;
        if (remainingUseTicks % 10 != 0) return;
        boolean leveledUp = ToolXpHelper.addXp(stack, 2);
        if (leveledUp && player instanceof ServerPlayer sp) {
            LevelUpHelper.notifyLevelUp(sp, stack, level);
        }
    }
}
