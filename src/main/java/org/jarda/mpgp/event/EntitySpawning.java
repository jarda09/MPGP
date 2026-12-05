package org.jarda.mpgp.event;

import java.io.File;
import java.util.Locale;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.persistence.PersistentDataType;
import org.jarda.mpgp.config.ConfigManager;
import org.jarda.mpgp.message.MessageManager;

public class EntitySpawning {

    public static void spawningAsyc(CommandSender sender, String spawningName) {
        Bukkit.getScheduler().runTaskAsynchronously(ConfigManager.getPlugin(), () -> {
            File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
            if (!dataFile.exists())
                return;
            FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);

            Bukkit.getScheduler().runTask(ConfigManager.getPlugin(),
                    () -> spawning(sender, spawningName, mpgpDATA));
        });
    }

    public static void spawning(CommandSender sender, String spawningName, FileConfiguration mpgpDATA) {
        String basePath = "Spawning." + spawningName + ".";
        if (!mpgpDATA.contains("Spawning." + spawningName)) {
            MessageManager.spawningDoesNotExist(sender, spawningName);
            return;
        }

        World world = Bukkit.getWorld(mpgpDATA.getString(basePath + "World", ""));
        if (world == null) {
            warn("World of spawning point '" + spawningName + "' is not loaded - skipping.");
            return;
        }

        EntityType entityType = parseEntity(mpgpDATA.getString(basePath + "Entity"));
        if (entityType == null || !entityType.isSpawnable()) {
            warn("Spawning point '" + spawningName + "' has an invalid entity '"
                    + mpgpDATA.getString(basePath + "Entity") + "' - skipping.");
            return;
        }

        Location center = new Location(world,
                mpgpDATA.getInt(basePath + "Center.x") + 0.5,
                mpgpDATA.getInt(basePath + "Center.y"),
                mpgpDATA.getInt(basePath + "Center.z") + 0.5);
        int radius = mpgpDATA.getInt(basePath + "Radius");
        int spawnAmount = mpgpDATA.getInt(basePath + "SpawnAmount");
        int radiusAmount = mpgpDATA.getInt(basePath + "RadiusAmount");

        if (!world.isChunkLoaded(center.getBlockX() >> 4, center.getBlockZ() >> 4)) {
            if (ConfigManager.isDebugMode())
                ConfigManager.getPlugin().getLogger().info(
                        "Spawning point '" + spawningName + "' is in an unloaded chunk - skipping.");
            return;
        }

        int current = countEntities(center, entityType, radius);
        int toSpawn = Math.min(spawnAmount, radiusAmount - current);
        if (toSpawn <= 0) {
            if (ConfigManager.isDebugMode())
                ConfigManager.getPlugin().getLogger().info(
                        "Spawning point '" + spawningName + "' skipped - " + current + "/" + radiusAmount
                                + " " + entityType.name() + " already within radius " + radius + ".");
            return;
        }

        for (int i = 0; i < toSpawn; i++) {
            Entity entity = world.spawnEntity(center, entityType);
            entity.getPersistentDataContainer().set(SpawningLoot.key(),
                    PersistentDataType.STRING, spawningName);
        }

        if (!ConfigManager.isQuietMode()) {
            MessageManager.entitiesSpawned(sender, toSpawn, entityType.name());
        }
    }

    private static int countEntities(Location center, EntityType type, int radius) {
        double radiusSq = (double) radius * radius;
        return center.getWorld().getNearbyEntities(center, radius, radius, radius,
                e -> e.getType() == type && e.getLocation().distanceSquared(center) <= radiusSq)
                .size();
    }

    private static EntityType parseEntity(String name) {
        if (name == null)
            return null;
        try {
            return EntityType.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static void warn(String message) {
        ConfigManager.getPlugin().getLogger().warning(message);
    }
}