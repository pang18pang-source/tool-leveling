package com.toolleveling;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;

public class ToolConfig {
    public static final String CONFIG_FILE = "toolleveling.json";

    public int[] xpTable = new int[]{100, 200, 500, 1000, 1500, 3000, 5000, 7500, 10000, 20000};
    public int maxLevel = 10;
    public int durabilityBonusPerLevel = 50;
    public int level10BonusDurability = 500;
    public float speedBonusPerLevel = 0.1f;
    public float level10ExtraSpeed = 0.5f;
    public float maxSpeedBonus = Float.MAX_VALUE;

    private static ToolConfig instance;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static ToolConfig get() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        Path configFile = FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE);
        if (Files.exists(configFile)) {
            try (BufferedReader reader = Files.newBufferedReader(configFile)) {
                instance = GSON.fromJson(reader, ToolConfig.class);
            } catch (Exception e) {
                instance = new ToolConfig();
            }
        } else {
            instance = new ToolConfig();
            save();
        }
    }

    public static void save() {
        Path configFile = FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE);
        try (BufferedWriter writer = Files.newBufferedWriter(configFile)) {
            GSON.toJson(instance, writer);
        } catch (Exception e) {
            ToolLevelingMod.LOGGER.error("Failed to save config", e);
        }
    }

    public int getXpForLevel(int level) {
        if (level < 0 || level >= xpTable.length) {
            return 99999;
        }
        return xpTable[level];
    }

    public float getSpeedBonusForLevel(int level) {
        if (level <= 0) return 0.0f;
        float bonus = level * speedBonusPerLevel;
        if (level >= maxLevel) {
            bonus += level10ExtraSpeed;
        }
        return Math.min(bonus, maxSpeedBonus);
    }
}
