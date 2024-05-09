package org.jarda.mpgp.event;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.scheduler.BukkitRunnable;
import org.jarda.mpgp.config.ConfigManager;
import org.jarda.mpgp.message.MessageManager;

public class EntitySpawning {
    
    public static void spawningAsyc(CommandSender sender, String spawningName) {
        new BukkitRunnable() {
            @Override
            public void run() {
                File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
                if (!dataFile.exists()) return;
                FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
                spawning(sender, spawningName, mpgpDATA);
            }
        }.runTaskAsynchronously(ConfigManager.getPlugin());
    }
    public static void spawning(CommandSender sender, String spawningName, FileConfiguration mpgpDATA) {
        
        if (mpgpDATA.contains("Spawning." + spawningName)) {
            String basePath = "Spawning." + spawningName + ".";
            EntityType entityType = EntityType.valueOf(mpgpDATA.getString(basePath + "Entity"));
            int x = mpgpDATA.getInt(basePath + "Center." + "x");
            int y = mpgpDATA.getInt(basePath + "Center." + "y");
            int z = mpgpDATA.getInt(basePath + "Center." + "z");
            String worldName = mpgpDATA.getString(basePath + "World");
            World world = Bukkit.getWorld(worldName);
            int radius = mpgpDATA.getInt(basePath + "Radius");
            //int respawnTime = mpgpDATA.getInt(basePath + "RespawnTime");
            int spawnAmount = mpgpDATA.getInt(basePath + "SpawnAmount");
            int radiusAmount = mpgpDATA.getInt(basePath + "RadiusAmount");

            Location center = new Location(world, x, y, z);

            new BukkitRunnable() {
                @Override
                public void run(){
                    if (entitiesInRadius(radius, center, entityType, radiusAmount) < radiusAmount) {
                        int num = 0;
                        for (int i = 0; i < spawnAmount; i++) {
                            world.spawnEntity(center, entityType);
                            num++;
                        }
                        MessageManager.entitiesSpawned(sender, num, entityType.toString());
                    }
                }
            }.runTask(ConfigManager.getPlugin());
        } else {
            MessageManager.spawningDoesNotExist(sender, spawningName);
            return;
        }
    }
    private static boolean areChunksLoaded(Location center, int radius) {
        World world = center.getWorld();
        int x1 = (center.getBlockX() - radius) >> 4;
        int x2 = (center.getBlockX() + radius) >> 4;
        int z1 = (center.getBlockZ() - radius) >> 4;
        int z2 = (center.getBlockZ() + radius) >> 4;

        for (int x = x1; x <= x2; x++) {
            for (int z = z1; z <= z2; z++) {
                if (!world.isChunkLoaded(x, z)) return false;
            }
        }
        return true;
    }
    private static int entitiesInRadius(int radius, Location center, EntityType entityType, int radiusAmount) {
        if (!areChunksLoaded(center, radius)) return radiusAmount;

        List<Entity> nearbyEntities = center.getWorld().getEntities().stream()
            .filter(e -> e.getType() == entityType && e.getLocation().distance(center) <= radius)
            .collect(Collectors.toList());
        return nearbyEntities.size();
    }
}
