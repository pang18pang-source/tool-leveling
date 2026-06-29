package com.toolleveling;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ToolLevelingMod implements ModInitializer {
    public static final String MOD_ID = "toolleveling";
    public static final Logger LOGGER = LoggerFactory.getLogger("toolleveling");

    public static boolean isSupportedTool(ItemStack stack) {
        if (stack.isEmpty()) return false;
        var item = stack.getItem();
        return stack.has(DataComponents.TOOL)
                || item instanceof ShearsItem
                || item instanceof FishingRodItem
                || item instanceof BrushItem;
    }

    @Override
    public void onInitialize() {
        ToolConfig.load();
        LOGGER.info("[ToolLeveling] Mod initialized!");
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("toollevel")
                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .then(Commands.literal("set")
                    .then(Commands.argument("level", IntegerArgumentType.integer(0, ToolConfig.get().maxLevel))
                        .executes(ctx -> {
                            int level = IntegerArgumentType.getInteger(ctx, "level");
                            ServerPlayer player = ctx.getSource().getPlayer();
                            return setToolLevel(player, level, ctx.getSource());
                        })))
                .then(Commands.literal("setplayer")
                    .then(Commands.argument("level", IntegerArgumentType.integer(0, ToolConfig.get().maxLevel))
                        .then(Commands.argument("player", EntityArgument.player())
                            .executes(ctx -> {
                                int level = IntegerArgumentType.getInteger(ctx, "level");
                                ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                                return setToolLevel(target, level, ctx.getSource());
                            }))))
                .then(Commands.literal("check")
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayer();
                        ItemStack stack = player.getMainHandItem();
                        if (!isSupportedTool(stack)) {
                            ctx.getSource().sendFailure(Component.literal("Hold a supported tool!"));
                            return 0;
                        }
                        int level = ToolXpHelper.getLevel(stack);
                        int xp = ToolXpHelper.getXp(stack);
                        int xpNeeded = ToolXpHelper.getXpForNextLevel(level);
                        ctx.getSource().sendSuccess(() -> Component.literal(stack.getHoverName().getString() + " | Lv." + level + " | XP: " + xp + "/" + xpNeeded), false);
                        return level;
                    }))
                .then(Commands.literal("reset")
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayer();
                        ItemStack stack = player.getMainHandItem();
                        if (!isSupportedTool(stack)) {
                            ctx.getSource().sendFailure(Component.literal("Hold a supported tool!"));
                            return 0;
                        }
                        ToolXpHelper.resetNbt(stack);
                        ctx.getSource().sendSuccess(() -> Component.literal("Tool reset to Level 0!"), false);
                        return 1;
                    }))
                .then(Commands.literal("reloadconfig")
                    .executes(ctx -> {
                        ToolConfig.load();
                        ctx.getSource().sendSuccess(() -> Component.literal("Config reloaded!"), false);
                        return 1;
                    }))
            )
        );
    }

    private int setToolLevel(ServerPlayer player, int level, CommandSourceStack source) {
        ItemStack stack = player.getMainHandItem();
        if (!isSupportedTool(stack)) {
            source.sendFailure(Component.literal(player.getName().getString() + " must hold a supported tool!"));
            return 0;
        }
        ToolXpHelper.setLevel(stack, level);
        source.sendSuccess(() -> Component.literal(player.getName().getString() + "'s held tool set to Level " + level + "!"), false);
        return 1;
    }
}
