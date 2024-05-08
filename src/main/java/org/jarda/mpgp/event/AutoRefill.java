package org.jarda.mpgp.event;

import java.io.File;

import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.scheduler.BukkitRunnable;
import org.jarda.mpgp.config.ConfigManager;

public class AutoRefill {
    public static void timing() {
        File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
        if (!dataFile.exists()) return;
        FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
        ConfigurationSection regions = mpgpDATA.getConfigurationSection("Regions");
        if (regions == null) return;
        for (String key : regions.getKeys(false)) {
            ConfigurationSection regionName = regions.getConfigurationSection(key);
            int refillTime = regionName.getInt("RefillTime") * 20 * 60;
            new BukkitRunnable() {
                @Override
                public void run() {
                    ArchRegion.refillAsync(Bukkit.getConsoleSender(), regionName.getName());
                }
            }.runTaskTimerAsynchronously(ConfigManager.getPlugin(), 0, refillTime);
        }
    }
}
