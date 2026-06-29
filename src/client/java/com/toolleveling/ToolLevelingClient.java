package com.toolleveling;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

public class ToolLevelingClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("toolleveling", "rainbow_tick"),
            (graphics, deltaTracker) -> RainbowAnimator.increment()
        );
    }
}
