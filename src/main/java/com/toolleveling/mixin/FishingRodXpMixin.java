package com.toolleveling.mixin;

import com.toolleveling.LevelUpHelper;
import com.toolleveling.ToolXpHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingHook.class)
public class FishingRodXpMixin {

    @Inject(method = "retrieve", at = @At("RETURN"))
    private void onReel(ItemStack usedStack, CallbackInfoReturnable<Integer> cir) {
        if (cir.getReturnValue() <= 0) return;
        FishingHook hook = (FishingHook) (Object) this;
        Player player = hook.getPlayerOwner();
        if (player == null || player.level().isClientSide()) return;
        ItemStack rodStack = player.getMainHandItem();
        if (!(rodStack.getItem() instanceof FishingRodItem)) {
            rodStack = player.getOffhandItem();
        }
        if (!(rodStack.getItem() instanceof FishingRodItem)) return;
        boolean leveledUp = ToolXpHelper.addXp(rodStack, 5);
        if (leveledUp && player instanceof ServerPlayer sp) {
            LevelUpHelper.notifyLevelUp(sp, rodStack, player.level());
        }
    }
}
