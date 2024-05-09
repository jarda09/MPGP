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
        ConfigurationSection spawning = mpgpDATA.getConfigurationSection("Spawning");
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
        if (spawning == null) return;
        for (String key : spawning.getKeys(false)) {
            ConfigurationSection spawningName = spawning.getConfigurationSection(key);
            int respawnTime = spawningName.getInt("RespawnTime") * 20 * 60;
            new BukkitRunnable() {
                @Override
                public void run() {
                    EntitySpawning.spawningAsyc(Bukkit.getConsoleSender(), spawningName.getName());
                }
            }.runTaskTimerAsynchronously(ConfigManager.getPlugin(), 0, respawnTime);
        }
    }
}
