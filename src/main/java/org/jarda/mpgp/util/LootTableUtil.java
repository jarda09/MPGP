package org.jarda.mpgp.util;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.configuration.ConfigurationSection;
import org.jarda.mpgp.config.ConfigManager;

public class LootTableUtil {

    public static List<String> getLootTableNames(){
        List<String> lootTableNames = new ArrayList<>();
        ConfigurationSection archaeologySection = ConfigManager.getConfig().getConfigurationSection("Archaeology");
        for (String key : archaeologySection.getKeys(false)) {
            lootTableNames.add(key);
        }
        return lootTableNames;
    }

    public static List<String> getLootTableItemsNames(String lootTable) {
        List<String> lootTablesItemsNames = new ArrayList<>();
        
        ConfigurationSection archaeologySection = ConfigManager.getConfig().getConfigurationSection("Archaeology");
        ConfigurationSection lootTableSection = archaeologySection.getConfigurationSection(lootTable);
        List<String> items = lootTableSection.getStringList("Items");
        lootTablesItemsNames.addAll(items);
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