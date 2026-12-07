package org.jarda.mpgp.config;

import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.jarda.mpgp.event.AutoRefill;
import org.jarda.mpgp.event.SpawningLoot;
import org.jarda.mpgp.message.MessageManager;
import org.jarda.mpgp.util.LootTableUtil;

public class ConfigManager {
    public static JavaPlugin plugin;
    public static LootTableUtil lootTableUtil;
    public static volatile boolean quietMode = false;
    public static volatile boolean debugMode = false;

    public ConfigManager(JavaPlugin plugin) {
        ConfigManager.plugin = plugin;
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
        getPlugin().reloadConfig();
        loadSettings();
        SpawningLoot.clearCache();
        AutoRefill.timing();
        MessageManager.reload(sender);
    }

    public static boolean isQuietMode() {
        return quietMode;
    }

    public static boolean isDebugMode() {
        return debugMode;
    }

    public static int getDefaultRefillTime() {
        return getConfig().getInt("Region_Defaults.RefillTime", 60);
    }

    public static int getDefaultRefillPercent() {
        return getConfig().getInt("Region_Defaults.Refill%", 50);
    }

    public static String getDefaultLootTable() {
        return getConfig().getString("Region_Defaults.LootTable", "ALL");
    }

    public static int getDefaultSpawnTime() {
        return getConfig().getInt("Spawning_Defaults.RespawnTime", 60);
    }

    public static int getDefaultSpawnRadius() {
        return getConfig().getInt("Spawning_Defaults.Radius", 50);
    }

    public static int getDefaultSpawnAmount() {
        return getConfig().getInt("Spawning_Defaults.SpawnAmount", 1);
    }

    public static int getDefaultSpawnRadiusAmount() {
        return getConfig().getInt("Spawning_Defaults.RadiusAmount", 1);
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

    public static LootTableUtil getLootTableUtil() {
        return lootTableUtil;
    }

    public static void setLootTableUtil(LootTableUtil lootTableUtil) {
        ConfigManager.lootTableUtil = lootTableUtil;
    }
}