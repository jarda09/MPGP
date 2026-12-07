package org.jarda.mpgp.event;

import java.util.Locale;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.persistence.PersistentDataType;
import org.jarda.mpgp.config.ConfigManager;
import org.jarda.mpgp.message.MessageManager;
import org.jarda.mpgp.config.DataConfig;

public class EntitySpawning {

    public static void spawningAsyc(CommandSender sender, String spawningName) {
        Bukkit.getAsyncScheduler().runNow(ConfigManager.getPlugin(), t -> {
            if (!DataConfig.getDataFile().exists())
                return;
            FileConfiguration mpgpDATA = DataConfig.loadData();

            String basePath = "Spawning." + spawningName + ".";
            World world = Bukkit.getWorld(mpgpDATA.getString(basePath + "World", ""));
            if (!mpgpDATA.contains("Spawning." + spawningName) || world == null) {
                spawning(sender, spawningName, mpgpDATA);
                return;
            }

            Location center = new Location(world,
                    mpgpDATA.getInt(basePath + "Center.x"), 0, mpgpDATA.getInt(basePath + "Center.z"));
            Bukkit.getRegionScheduler().execute(ConfigManager.getPlugin(), center,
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

        int cx = center.getBlockX() >> 4, cz = center.getBlockZ() >> 4;
        if (!world.isChunkLoaded(cx, cz)
                || world.getChunkAt(cx, cz).getLoadLevel() != Chunk.LoadLevel.ENTITY_TICKING) {
            if (ConfigManager.isDebugMode())
                ConfigManager.getPlugin().getLogger().info(
                        "Spawning point '" + spawningName + "' is not entity-ticking (no player nearby) - skipping.");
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