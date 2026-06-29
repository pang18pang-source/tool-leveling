package com.toolleveling.mixin;

import com.toolleveling.LevelUpHelper;
import com.toolleveling.ToolXpHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Sheep.class)
public class ShearsXpMixin {

    @Inject(method = "mobInteract", at = @At("RETURN"))
    private void onShearSheep(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (player.level().isClientSide()) return;
        if (!cir.getReturnValue().consumesAction()) return;
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof ShearsItem)) return;
        boolean leveledUp = ToolXpHelper.addXp(stack, 3);
        if (leveledUp && player instanceof ServerPlayer sp) {
            LevelUpHelper.notifyLevelUp(sp, stack, player.level());
        }
    }
}
