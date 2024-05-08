package org.jarda.mpgp.util;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jarda.mpgp.config.ConfigManager;

public class RegionListUtil {
    public List<String> getRegionNames() {
        File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
        FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
        ConfigurationSection regionNamesSection = mpgpDATA.getConfigurationSection("Regions");
        if (regionNamesSection == null) {
            return new ArrayList<>();
        }

        Set<String> regionName = regionNamesSection.getKeys(false);
        return new ArrayList<>(regionName);
    }
}
