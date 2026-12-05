package org.jarda.mpgp.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.bukkit.configuration.ConfigurationSection;
import org.jarda.mpgp.config.ConfigManager;

public class LootTableUtil {

    public static List<String> getLootTableNames() {
        ConfigurationSection archaeologySection = ConfigManager.getConfig().getConfigurationSection("Archaeology");
        return archaeologySection == null ? new ArrayList<>() : new ArrayList<>(archaeologySection.getKeys(false));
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
                lootTablesItemsNames.add(material.toString());
            }
        }
        return lootTablesItemsNames;
    }

    public static List<String> getTagsList() {
        ConfigurationSection tagsSection = ConfigManager.getConfig().getConfigurationSection("Tags");
        return tagsSection == null ? new ArrayList<>() : new ArrayList<>(tagsSection.getKeys(false));
    }
}