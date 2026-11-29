package org.jarda.mpgp.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.bukkit.configuration.ConfigurationSection;
import org.jarda.mpgp.config.ConfigManager;

public class LootTableUtil {

    public static List<String> getLootTableNames() {
        List<String> lootTableNames = new ArrayList<>();
        ConfigurationSection archaeologySection = ConfigManager.getConfig().getConfigurationSection("Archaeology");
        for (String key : archaeologySection.getKeys(false)) {
            lootTableNames.add(key);
        }
        return lootTableNames;
    }

    public static boolean lootTableExists(String lootTable) {
        ConfigurationSection archaeology = ConfigManager.getConfig().getConfigurationSection("Archaeology");
        return archaeology != null && archaeology.isConfigurationSection(lootTable);
    }

    public static List<String> getLootTableItemsNames(String lootTable) {
        List<String> lootTablesItemsNames = new ArrayList<>();

        if (!lootTableExists(lootTable))
            return lootTablesItemsNames;

        ConfigurationSection archaeologySection = ConfigManager.getConfig().getConfigurationSection("Archaeology");
        ConfigurationSection lootTableSection = archaeologySection.getConfigurationSection(lootTable);
        List<Map<?, ?>> items = lootTableSection.getMapList("Items");
        for (Map<?, ?> item : items) {
            Object material = item.get("material");
            if (material != null) {
                lootTablesItemsNames.add((String) material.toString());
            }
        }
        return lootTablesItemsNames;
    }

    public static List<String> getTagsList() {
        List<String> tagsList = new ArrayList<>();
        ConfigurationSection tagsSection = ConfigManager.getConfig().getConfigurationSection("Tags");
        for (String key : tagsSection.getKeys(false)) {
            tagsList.add(key);
        }
        return tagsList;
    }
}