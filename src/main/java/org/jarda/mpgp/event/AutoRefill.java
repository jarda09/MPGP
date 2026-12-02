package org.jarda.mpgp.event;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.scheduler.BukkitTask;
import org.jarda.mpgp.config.ConfigManager;

public class AutoRefill {
    private static List<BukkitTask> tasks = new ArrayList<>();
    private static final long STAGGER_TICKS = 20;

    public static void timing() {
        stopTasks();
        ArchRegion.clearRunning();
        Bukkit.getScheduler().runTaskAsynchronously(ConfigManager.getPlugin(), () -> {

            File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
            if (!dataFile.exists())
                return;
            FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);

            Bukkit.getScheduler().runTask(ConfigManager.getPlugin(), () -> schedule(mpgpDATA));
        });
    }

    private static void schedule(FileConfiguration mpgpDATA) {
        long offset = STAGGER_TICKS;

        ConfigurationSection regions = mpgpDATA.getConfigurationSection("Regions");
        if (regions != null) {
            for (String name : regions.getKeys(false)) {
                long period = minutesToTicks(regions.getInt(name + ".RefillTime"), name);
                if (period <= 0)
                    continue;

                tasks.add(Bukkit.getScheduler().runTaskTimer(ConfigManager.getPlugin(),
                        () -> ArchRegion.refillAsync(Bukkit.getConsoleSender(), name),
                        offset, period));
                offset += STAGGER_TICKS;
            }
        }

        ConfigurationSection spawning = mpgpDATA.getConfigurationSection("Spawning");
        if (spawning != null) {
            for (String name : spawning.getKeys(false)) {
                long period = minutesToTicks(spawning.getInt(name + ".RespawnTime"), name);
                if (period <= 0)
                    continue;

                tasks.add(Bukkit.getScheduler().runTaskTimer(ConfigManager.getPlugin(),
                        () -> EntitySpawning.spawningAsyc(Bukkit.getConsoleSender(), name),
                        offset, period));
                offset += STAGGER_TICKS;
            }
        }
    }

    private static long minutesToTicks(int minutes, String name) {
        if (minutes <= 0) {
            ConfigManager.getPlugin().getLogger().warning(
                    "'" + name + "' has an invalid refill/respawn time (" + minutes + ") - skipping.");
            return -1;
        }
        return minutes * 20L * 60L;
    }

    public static void stopTasks() {
        for (BukkitTask task : tasks) {
            task.cancel();
        }
        tasks.clear();
    }
}
