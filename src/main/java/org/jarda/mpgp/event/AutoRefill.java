package org.jarda.mpgp.event;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.jarda.mpgp.config.ConfigManager;
import org.jarda.mpgp.config.DataConfig;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;

public class AutoRefill {
    private static final List<ScheduledTask> tasks = new ArrayList<>();
    private static final AtomicInteger generation = new AtomicInteger();
    private static final long STAGGER_TICKS = 20;

    public static void timing() {
        timing(false);
    }

    public static void timing(boolean runNow) {
        stopTasks();
        int gen = generation.get();

        Bukkit.getAsyncScheduler().runNow(ConfigManager.getPlugin(), t -> {
            FileConfiguration mpgpDATA = DataConfig.loadData();
            schedule(mpgpDATA, runNow, gen);
        });
    }

    private static synchronized void schedule(FileConfiguration mpgpDATA, boolean runNow, int gen) {
        if (gen != generation.get())
            return;

        long offset = STAGGER_TICKS;

        ConfigurationSection regions = mpgpDATA.getConfigurationSection("Regions");
        if (regions != null) {
            for (String name : regions.getKeys(false)) {
                long period = minutesToTicks(regions.getInt(name + ".RefillTime"), name);
                if (period <= 0)
                    continue;

                long delay = runNow ? offset : period + offset;
                tasks.add(Bukkit.getGlobalRegionScheduler().runAtFixedRate(ConfigManager.getPlugin(),
                        t -> ArchRegion.refillAsync(Bukkit.getConsoleSender(), name),
                        delay, period));
                offset += STAGGER_TICKS;
            }
        }

        ConfigurationSection spawning = mpgpDATA.getConfigurationSection("Spawning");
        if (spawning != null) {
            for (String name : spawning.getKeys(false)) {
                long period = minutesToTicks(spawning.getInt(name + ".RespawnTime"), name);
                if (period <= 0)
                    continue;

                long delay = runNow ? offset : period + offset;
                tasks.add(Bukkit.getGlobalRegionScheduler().runAtFixedRate(ConfigManager.getPlugin(),
                        t -> EntitySpawning.spawningAsyc(Bukkit.getConsoleSender(), name),
                        delay, period));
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

    public static synchronized void stopTasks() {
        generation.incrementAndGet();
        for (ScheduledTask task : tasks) {
            task.cancel();
        }
        tasks.clear();
    }
}