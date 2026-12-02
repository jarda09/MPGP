package org.jarda.mpgp.config;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.jarda.mpgp.event.AutoRefill;
import org.jarda.mpgp.message.MessageManager;
import org.jarda.mpgp.util.LootTableUtil;

public class ConfigManager {
    public static JavaPlugin plugin;
    public static FileConfiguration config;
    public static LootTableUtil lootTableUtil;
    public static boolean quietMode = false;
    public static boolean debugMode = false;

    public ConfigManager(JavaPlugin plugin) {
        ConfigManager.plugin = plugin;
        ConfigManager.config = plugin.getConfig();
        loadSettings();
    }

    public static void loadSettings() {
        FileConfiguration config = getConfig();
        quietMode = config.getBoolean("Quiet_mode", false);
        debugMode = config.getBoolean("Debug_mode", false);
    }

    public static void getLootTables(CommandSender sender) {
        List<String> lootTablesNames = LootTableUtil.getLootTableNames();
        StringBuilder lootTableMessage = new StringBuilder("- ");
        String joinLootTableNames = String.join(", ", lootTablesNames);
        lootTableMessage.append(joinLootTableNames);

        MessageManager.lootTableListHead(sender);
        MessageManager.lootTableList(sender, lootTableMessage.toString());
    }

    public static void getLootTablesItems(CommandSender sender, String args) {
        List<String> lootTablesItemsNames = LootTableUtil.getLootTableItemsNames(args);
        if (lootTablesItemsNames == null || lootTablesItemsNames.isEmpty()) {
            MessageManager.lootTableNotFound(sender, args);
            return;
        }
        StringBuilder itemsMessage = new StringBuilder("- ");
        String joinlootItems = String.join(", ", lootTablesItemsNames);
        itemsMessage.append(joinlootItems);

        MessageManager.lootTableItemsListHead(sender, args);
        MessageManager.lootTableItemsList(sender, itemsMessage.toString());
    }

    public static void getTagsList(CommandSender sender) {
        List<String> tagsNames = LootTableUtil.getTagsList();
        StringBuilder tagsMessage = new StringBuilder("- ");
        String joinTagNames = String.join(", ", tagsNames);
        tagsMessage.append(joinTagNames);

        MessageManager.tagsList(sender, tagsMessage.toString());
    }

    public static void reload(CommandSender sender) {
        File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
        try {
            mpgpDATA.save(dataFile);
            ConfigManager.getPlugin().reloadConfig();
            loadSettings();
            AutoRefill.timing();
            MessageManager.reload(sender);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean isQuietMode() {
        return quietMode;
    }

    public static boolean isDebugMode() {
        return debugMode;
    }

    public static Map<String, Object> getRegionDefaults() {
        return config.getConfigurationSection("Region_Defaults").getValues(false);
    }

    public static Integer getDefaultRefillTime() {
        return (Integer) getRegionDefaults().get("RefillTime");
    }

    public static Integer getDefaultRefillPercent() {
        return (Integer) getRegionDefaults().get("Refill%");
    }

    public static String getDefaultLootTable() {
        return (String) getRegionDefaults().get("LootTable");
    }

    public static Map<String, Object> getSpawningDefaults() {
        return config.getConfigurationSection("Spawning_Defaults").getValues(false);
    }

    public static Integer getDefaultSpawnTime() {
        return (Integer) getSpawningDefaults().get("RespawnTime");
    }

    public static Integer getDefaultSpawnRadius() {
        return (Integer) getSpawningDefaults().get("Radius");
    }

    public static Integer getDefaultSpawnAmount() {
        return (Integer) getSpawningDefaults().get("SpawnAmount");
    }

    public static Integer getDefaultSpawnRadiusAmount() {
        return (Integer) getSpawningDefaults().get("RadiusAmount");
    }

    public static FileConfiguration getConfig() {
        return plugin.getConfig();
    }

    public static JavaPlugin getPlugin() {
        return plugin;
    }

    public static void setPlugin(JavaPlugin plugin) {
        ConfigManager.plugin = plugin;
    }

    public static void setConfig(FileConfiguration config) {
        ConfigManager.config = config;
    }

    public static LootTableUtil getLootTableUtil() {
        return lootTableUtil;
    }

    public static void setLootTableUtil(LootTableUtil lootTableUtil) {
        ConfigManager.lootTableUtil = lootTableUtil;
    }
}