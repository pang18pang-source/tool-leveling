package com.toolleveling.mixin;

import com.toolleveling.LevelUpHelper;
import com.toolleveling.ToolXpHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public class MiningXpMixin {

    @Inject(method = "mineBlock", at = @At("TAIL"))
    private void onMineBlock(Level level, BlockState state, BlockPos pos, Player player, CallbackInfo ci) {
        if (level.isClientSide()) return;
        ItemStack stack = (ItemStack) (Object) this;
        if (!stack.has(DataComponents.TOOL)) return;
        if (state.getDestroySpeed(level, pos) <= 0.0f) return;
        boolean leveledUp = ToolXpHelper.addXp(stack, 1);
        if (leveledUp && player instanceof ServerPlayer sp) {
            LevelUpHelper.notifyLevelUp(sp, stack, level);
        }
    }
}
