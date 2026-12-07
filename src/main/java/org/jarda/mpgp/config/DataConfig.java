package org.jarda.mpgp.config;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.logging.Level;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.jarda.mpgp.event.AutoRefill;
import org.jarda.mpgp.event.RegionPositions;
import org.jarda.mpgp.event.SpawningLoot;
import org.jarda.mpgp.message.MessageManager;
import org.jarda.mpgp.util.LootTableUtil;

public class DataConfig {
    private static final String REGIONS = "Regions";
    private static final String SPAWNING = "Spawning";
    private static final UUID CONSOLE_UUID = new UUID(0L, 0L);

    // ==================== file ====================

    public static File getDataFile() {
        return new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
    }

    public static synchronized FileConfiguration loadData() {
        File file = getDataFile();
        return file.exists() ? YamlConfiguration.loadConfiguration(file) : new YamlConfiguration();
    }

    public static synchronized boolean saveData(FileConfiguration data) {
        try {
            data.save(getDataFile());
            return true;
        } catch (IOException e) {
            ConfigManager.getPlugin().getLogger().log(Level.SEVERE, "Could not save mpgpDATA.yml", e);
            return false;
        }
    }

    // ==================== arch regions ====================

    public static synchronized void registrationRegions(CommandSender sender, String regionName) {
        if (!validName(sender, regionName))
            return;

        UUID uuid = uuidOf(sender);
        Location loc1 = RegionPositions.getPosition1(uuid);
        Location loc2 = RegionPositions.getPosition2(uuid);
        if (loc1 == null || loc2 == null) {
            MessageManager.nullLoc(sender);
            return;
        }
        if (loc1.getWorld() != loc2.getWorld()) {
            MessageManager.differentWorlds(sender);
            return;
        }

        int refillTime = ConfigManager.getDefaultRefillTime();
        int refillPercent = ConfigManager.getDefaultRefillPercent();
        String lootTable = ConfigManager.getDefaultLootTable();

        FileConfiguration data = loadData();
        String path = REGIONS + "." + regionName + ".";
        data.set(path + "x1", loc1.getBlockX());
        data.set(path + "x2", loc2.getBlockX());
        data.set(path + "y1", loc1.getBlockY());
        data.set(path + "y2", loc2.getBlockY());
        data.set(path + "z1", loc1.getBlockZ());
        data.set(path + "z2", loc2.getBlockZ());
        data.set(path + "World", loc1.getWorld().getName());
        data.set(path + "RefillTime", refillTime);
        data.set(path + "Refill%", refillPercent);
        data.set(path + "LootTable", lootTable);

        if (saveData(data)) {
            MessageManager.savedRegion(sender, regionName, lootTable, refillPercent, refillTime);
            AutoRefill.timing();
        }
    }

    public static synchronized void removeRegion(CommandSender sender, String regionName) {
        if (remove(sender, REGIONS, regionName)) {
            MessageManager.removedRegion(sender, regionName);
            AutoRefill.timing();
        }
    }

    public static synchronized void setRefillTime(CommandSender sender, String regionName, String time) {
        Integer refillTime = parsePositive(sender, time);
        if (refillTime == null)
            return;
        if (setValue(sender, REGIONS, regionName, "RefillTime", refillTime)) {
            MessageManager.setRegionRefillTime(sender, regionName, refillTime);
            AutoRefill.timing();
        }
    }

    public static synchronized void setRefillPercent(CommandSender sender, String regionName, String percent) {
        Integer refillPercent = parseInt(sender, percent);
        if (refillPercent == null)
            return;
        refillPercent = Math.max(0, Math.min(100, refillPercent));
        if (setValue(sender, REGIONS, regionName, "Refill%", refillPercent))
            MessageManager.setRegionRefillPercent(sender, regionName, refillPercent);
    }

    public static synchronized void setLootTable(CommandSender sender, String regionName, String lootTable) {
        if (!LootTableUtil.getTagsList().contains(lootTable)) {
            MessageManager.wrongSetLootTable(sender, lootTable);
            return;
        }
        if (setValue(sender, REGIONS, regionName, "LootTable", lootTable))
            MessageManager.setRegionLootTable(sender, regionName, lootTable);
    }

    public static void getRegions(CommandSender sender) {
        MessageManager.regionNameListHead(sender);
        MessageManager.regionNameList(sender, "- " + String.join(", ", getRegionNames()));
    }

    // ==================== spawning ====================

    public static synchronized void registrationSpawning(CommandSender sender, String name, String entity) {
        String spawningName = name.trim();
        if (!validName(sender, spawningName))
            return;

        Location loc1 = RegionPositions.getPosition1(uuidOf(sender));
        if (loc1 == null) {
            MessageManager.nullLoc1(sender);
            return;
        }

        EntityType entityType = parseEntity(sender, entity);
        if (entityType == null)
            return;

        int respawnTime = ConfigManager.getDefaultSpawnTime();
        int radius = ConfigManager.getDefaultSpawnRadius();
        int spawnAmount = ConfigManager.getDefaultSpawnAmount();
        int radiusAmount = ConfigManager.getDefaultSpawnRadiusAmount();

        FileConfiguration data = loadData();
        String path = SPAWNING + "." + spawningName + ".";
        data.set(path + "Entity", entityType.name());
        data.set(path + "Center.x", loc1.getBlockX());
        data.set(path + "Center.y", loc1.getBlockY());
        data.set(path + "Center.z", loc1.getBlockZ());
        data.set(path + "World", loc1.getWorld().getName());
        data.set(path + "RespawnTime", respawnTime);
        data.set(path + "Radius", radius);
        data.set(path + "SpawnAmount", spawnAmount);
        data.set(path + "RadiusAmount", radiusAmount);
        data.set(path + "Loot", new ArrayList<>(List.of(SpawningLoot.DEFAULT)));

        if (saveData(data)) {
            MessageManager.savedSpawning(sender, spawningName, entityType.name(),
                    respawnTime, radius, spawnAmount, radiusAmount);
            AutoRefill.timing();
            SpawningLoot.clearCache();
        }
    }

    public static synchronized void spawnDelete(CommandSender sender, String spawnName) {
        if (remove(sender, SPAWNING, spawnName)) {
            MessageManager.spawningRemoved(sender, spawnName);
            SpawningLoot.clearCache();
            AutoRefill.timing();
        }
    }

    public static synchronized void setSpawningEntity(CommandSender sender, String spawnName, String entity) {
        EntityType entityType = parseEntity(sender, entity);
        if (entityType == null)
            return;
        if (setValue(sender, SPAWNING, spawnName, "Entity", entityType.name()))
            MessageManager.setSpawningEntity(sender, spawnName, entityType.name());
    }

    public static synchronized void setSpawningRespawnTime(CommandSender sender, String spawnName, String time) {
        Integer respawnTime = parsePositive(sender, time);
        if (respawnTime == null)
            return;
        if (setValue(sender, SPAWNING, spawnName, "RespawnTime", respawnTime)) {
            MessageManager.setSpawningRespawnTime(sender, spawnName, respawnTime);
            AutoRefill.timing();
        }
    }

    public static synchronized void setSpawningRadius(CommandSender sender, String spawnName, String rad) {
        Integer radius = parsePositive(sender, rad);
        if (radius != null && setValue(sender, SPAWNING, spawnName, "Radius", radius))
            MessageManager.setSpawningRadius(sender, spawnName, radius);
    }

    public static synchronized void setSpawningSpawnAmount(CommandSender sender, String spawnName, String am) {
        Integer amount = parsePositive(sender, am);
        if (amount != null && setValue(sender, SPAWNING, spawnName, "SpawnAmount", amount))
            MessageManager.setSpawningSpawnAmount(sender, spawnName, amount);
    }

    public static synchronized void setSpawningRadiusAmount(CommandSender sender, String spawnName, String am) {
        Integer amount = parsePositive(sender, am);
        if (amount != null && setValue(sender, SPAWNING, spawnName, "RadiusAmount", amount))
            MessageManager.setSpawningRadiusAmount(sender, spawnName, amount);
    }

    public static void getSpawning(CommandSender sender) {
        MessageManager.spawningNameList(sender, "- " + String.join(", ", getSpawningNames()));
    }

    // ==================== Utils ====================

    private static synchronized boolean setValue(CommandSender sender, String section, String name, String key,
            Object value) {
        FileConfiguration data = loadData();
        if (!exists(sender, data, section, name))
            return false;
        data.set(section + "." + name + "." + key, value);
        return saveData(data);
    }

    private static synchronized boolean remove(CommandSender sender, String section, String name) {
        FileConfiguration data = loadData();
        if (!exists(sender, data, section, name))
            return false;
        data.set(section + "." + name, null);
        return saveData(data);
    }

    private static boolean exists(CommandSender sender, FileConfiguration data, String section, String name) {
        if (data.contains(section + "." + name))
            return true;
        if (section.equals(REGIONS))
            MessageManager.regionDoesNotExist(sender, name);
        else
            MessageManager.spawningDoesNotExist(sender, name);
        return false;
    }

    private static Integer parseInt(CommandSender sender, String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            MessageManager.wrongNum(sender);
            return null;
        }
    }

    private static Integer parsePositive(CommandSender sender, String value) {
        Integer number = parseInt(sender, value);
        if (number != null && number <= 0) {
            MessageManager.wrongNum(sender);
            return null;
        }
        return number;
    }

    private static EntityType parseEntity(CommandSender sender, String entity) {
        try {
            EntityType type = EntityType.valueOf(entity.trim().toUpperCase(Locale.ROOT));
            if (type.isSpawnable())
                return type;
        } catch (IllegalArgumentException ignored) {
        }
        MessageManager.wrongEntity(sender, entity);
        return null;
    }

    private static UUID uuidOf(CommandSender sender) {
        return sender instanceof Player player ? player.getUniqueId() : CONSOLE_UUID;
    }

    public static List<String> getRegionNames() {
        return getKeys(REGIONS);
    }

    public static List<String> getSpawningNames() {
        return getKeys(SPAWNING);
    }

    private static List<String> getKeys(String section) {
        ConfigurationSection s = loadData().getConfigurationSection(section);
        return s == null ? new ArrayList<>() : new ArrayList<>(s.getKeys(false));
    }

    public static synchronized FileConfiguration loadSpawning(CommandSender sender, String name) {
        FileConfiguration data = loadData();
        return exists(sender, data, SPAWNING, name) ? data : null;
    }

    public static String spawningPath(String name) {
        return SPAWNING + "." + name + ".";
    }

    private static boolean validName(CommandSender sender, String name) {
        if (name.contains(".")) {
            MessageManager.noDots(sender);
            return false;
        }
        return true;
    }
}