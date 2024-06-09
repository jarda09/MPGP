package org.jarda.mpgp.config;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.jarda.mpgp.event.RegionPositions;
import org.jarda.mpgp.message.MessageManager;
import org.jarda.mpgp.util.LootTableUtil;
import org.jarda.mpgp.util.MpgpDATAListUtil;

public class DataConfig {
    public static MpgpDATAListUtil mpgpDATAListUtil;
    static {
        mpgpDATAListUtil = new MpgpDATAListUtil();
    }

    public static void registrationRegions(CommandSender sender, String args) {
        String regionName = args;
        UUID uuid = sender instanceof Player ? ((Player) sender).getUniqueId() : UUID.fromString("00000000-0000-0000-0000-000000000000");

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

        File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
        int defaultRefillTime = ConfigManager.getDefaultRefillTime();
        int defaultRefillPercent = ConfigManager.getDefaultRefillPercent();
        String defaultLootTable = ConfigManager.getDefaultLootTable();

        String basePath = "Regions." + regionName + ".";
        mpgpDATA.set(basePath + "x1", loc1.getBlockX());
        mpgpDATA.set(basePath + "x2", loc2.getBlockX());
        mpgpDATA.set(basePath + "y1", loc1.getBlockY());
        mpgpDATA.set(basePath + "y2", loc2.getBlockY());
        mpgpDATA.set(basePath + "z1", loc1.getBlockZ());
        mpgpDATA.set(basePath + "z2", loc2.getBlockZ());
        mpgpDATA.set(basePath + "World", loc1.getWorld().getName());
        mpgpDATA.set(basePath + "RefillTime", defaultRefillTime);
        mpgpDATA.set(basePath + "Refill%", defaultRefillPercent);
        mpgpDATA.set(basePath + "LootTable", defaultLootTable);

        try {
            mpgpDATA.save(dataFile);
            MessageManager.savedRegion(sender, regionName, defaultLootTable, defaultRefillPercent, defaultRefillTime);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return;
    }

    public static void removeRegion(CommandSender sender, String args) {
        String regionName = args;
        File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
        if (!dataFile.exists()) return;
        FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
        if (mpgpDATA.contains("Regions." + regionName)) {
            mpgpDATA.set("Regions." + regionName, null);
            try {
                mpgpDATA.save(dataFile);
                MessageManager.removedRegion(sender, regionName);
            } catch (IOException e) {
                throw new RuntimeException(e);
            } 
        } else {
            MessageManager.regionDoesNotExist(sender, regionName);
        }
    }
    
    public static void setRefillTime(CommandSender sender, String regionName, String time) {
        int refillTime;
        try {
            refillTime = Integer.parseInt(time);
        } catch (NumberFormatException e) {
            MessageManager.wrongNum(sender);
            return;
        }
        File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
        if (!dataFile.exists()) return;
        FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
        if (mpgpDATA.contains("Regions." + regionName)) {
            mpgpDATA.set("Regions." + regionName + "." + "RefillTime", refillTime);
            try {
                mpgpDATA.save(dataFile);
                MessageManager.setRegionRefillTime(sender, regionName, refillTime);
            } catch (IOException e) {
                throw new RuntimeException(e);
            } 
        } else {
            MessageManager.regionDoesNotExist(sender, regionName);
        }
    }

    public static void setRefillPercent(CommandSender sender, String regionName, String percent) {
        int refillPercent;
        try {
            refillPercent = Integer.parseInt(percent);
            if (refillPercent > 100) {
                refillPercent = 100;
            }
        } catch (NumberFormatException e) {
            MessageManager.wrongNum(sender);
            return;
        }
        File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
        if (!dataFile.exists()) return;
        FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
        if (mpgpDATA.contains("Regions." + regionName)) {
            mpgpDATA.set("Regions." + regionName + "." + "Refill%", refillPercent);
            try {
                mpgpDATA.save(dataFile);
                MessageManager.setRegionRefillPercent(sender, regionName, refillPercent);
            } catch (IOException e) {
                throw new RuntimeException(e);
            } 
        } else {
            MessageManager.regionDoesNotExist(sender, regionName);
        }
    }

    public static void setLootTable(CommandSender sender, String regionName, String lootTable) {
        List<String> lootTables = new ArrayList<>();/*
        List<String> lootTableNames = LootTableUtil.getLootTableNames();
        for (String lootTableName : lootTableNames) {
            lootTables.add(lootTableName);
        }*/
        List<String> lootTableTags = LootTableUtil.getTagsList();
        for (String lootTableTag : lootTableTags) {
            lootTables.add(lootTableTag);
        }
        if (!lootTables.contains(lootTable)) {
            MessageManager.wrongSetLootTable(sender, lootTable);
            return;
        }
        File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
        if (!dataFile.exists()) return;
        FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
        if (mpgpDATA.contains("Regions." + regionName)) {
            mpgpDATA.set("Regions." + regionName + "." + "LootTable", lootTable);
            try {
                mpgpDATA.save(dataFile);
                MessageManager.setRegionLootTable(sender, regionName, lootTable);
            } catch (IOException e) {
                throw new RuntimeException(e);
            } 
        } else {
            MessageManager.regionDoesNotExist(sender, regionName);
        }
    }

    public static void getRegions(CommandSender sender) {
        List<String> regionNames = mpgpDATAListUtil.getRegionNames();
        StringBuilder regionsMessage = new StringBuilder("- ");
        String joinRegionNames = String.join(", ", regionNames);
        regionsMessage.append(joinRegionNames);
        
        MessageManager.regionNameListHead(sender);
        MessageManager.regionNameList(sender, regionsMessage.toString());
    }

    public static MpgpDATAListUtil getMpgpDATAListUtil() {
        return mpgpDATAListUtil;
    }

    public static void registrationSpawning(CommandSender sender, String name, String entity) {
        UUID uuid = sender instanceof Player ? ((Player) sender).getUniqueId() : UUID.fromString("00000000-0000-0000-0000-000000000000");
        Location loc1 = RegionPositions.getPosition1(uuid);
        String spawningName = name.trim();
        if (loc1 == null) {
            MessageManager.nullLoc1(sender);
            return;
        }
        File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        EntityType entityType;
        try {
            entityType = EntityType.valueOf(entity);
        } catch (IllegalArgumentException e) {
            MessageManager.wrongEntity(sender, entity);
            return;
        }
        FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
        int defaultSpawnTime = ConfigManager.getDefaultSpawnTime();
        int defaultSpawnRadius = ConfigManager.getDefaultSpawnRadius();
        int defaultSpawnAmount = ConfigManager.getDefaultSpawnAmount();
        int defaultSpawnRadiusAmount = ConfigManager.getDefaultSpawnRadiusAmount();

        String basePath = "Spawning." + spawningName + ".";
        mpgpDATA.set(basePath + "Entity", entityType.name());
        mpgpDATA.set(basePath + "Center." + "x", loc1.getBlockX());
        mpgpDATA.set(basePath + "Center." + "y", loc1.getBlockY());
        mpgpDATA.set(basePath + "Center." + "z", loc1.getBlockZ());
        mpgpDATA.set(basePath + "World", loc1.getWorld().getName());
        mpgpDATA.set(basePath + "RespawnTime", defaultSpawnTime);
        mpgpDATA.set(basePath + "Radius", defaultSpawnRadius);
        mpgpDATA.set(basePath + "SpawnAmount", defaultSpawnAmount);
        mpgpDATA.set(basePath + "RadiusAmount", defaultSpawnRadiusAmount);

        try {
            mpgpDATA.save(dataFile);
            MessageManager.savedSpawning(sender, spawningName, entityType.name().toString(), defaultSpawnTime, defaultSpawnRadius, defaultSpawnAmount, defaultSpawnRadiusAmount);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void spawnDelete(CommandSender sender, String spawnName) {
        File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
        if (!dataFile.exists()) return;
        FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
        if (mpgpDATA.contains("Spawning." + spawnName)) {
            mpgpDATA.set("Spawning." + spawnName, null);
            try {
                mpgpDATA.save(dataFile);
                MessageManager.spawningRemoved(sender, spawnName);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            MessageManager.spawningDoesNotExist(sender, spawnName);
        }
    }

    public static void setSpawningEntity(CommandSender sender, String spawnName, String entity) {
        File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
        if (!dataFile.exists()) return;
        FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
        EntityType entityType;
        try {
            entityType = EntityType.valueOf(entity);
        } catch (IllegalArgumentException e) {
            MessageManager.wrongEntity(sender, entity);
            return;
        }
        if (mpgpDATA.contains("Spawning." + spawnName)) {
            mpgpDATA.set("Spawning." + spawnName + "." + "Entity", entityType.name());
            try {
                mpgpDATA.save(dataFile);
                MessageManager.setSpawningEntity(sender, spawnName, entityType.name());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            MessageManager.spawningDoesNotExist(sender, spawnName);
        }
    }

    public static void setSpawningRespawnTime(CommandSender sender, String spawnName, String time) {
        File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
        if (!dataFile.exists()) return;
        int respawnTime;
        try {
            respawnTime = Integer.parseInt(time);
        } catch (NumberFormatException e) {
            MessageManager.wrongNum(sender);
            return;
        }
        FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
        if (mpgpDATA.contains("Spawning." + spawnName)) {
            mpgpDATA.set("Spawning." + spawnName + "." + "RespawnTime", respawnTime);
            try {
                mpgpDATA.save(dataFile);
                MessageManager.setSpawningRespawnTime(sender, spawnName, respawnTime);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            MessageManager.spawningDoesNotExist(sender, spawnName);
        }
    }

    public static void setSpawningRadius(CommandSender sender, String spawnName, String rad) {
        File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
        if (!dataFile.exists()) return;
        int radius;
        try {
            radius = Integer.parseInt(rad);
        } catch (NumberFormatException e) {
            MessageManager.wrongNum(sender);
            return;
        }
        FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
        if (mpgpDATA.contains("Spawning." + spawnName)) {
            mpgpDATA.set("Spawning." + spawnName + "." + "Radius", radius);
            try {
                mpgpDATA.save(dataFile);
                MessageManager.setSpawningRadius(sender, spawnName, radius);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            MessageManager.spawningDoesNotExist(sender, spawnName);
        }
    }

    public static void setSpawningSpawnAmount(CommandSender sender, String spawnName, String am) {
        File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
        if (!dataFile.exists()) return;
        int amount;
        try {
            amount = Integer.parseInt(am);
        } catch (NumberFormatException e) {
            MessageManager.wrongNum(sender);
            return;
        }
        FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
        if (mpgpDATA.contains("Spawning." + spawnName)) {
            mpgpDATA.set("Spawning." + spawnName + "." + "SpawnAmount", amount);
            try {
                mpgpDATA.save(dataFile);
                MessageManager.setSpawningSpawnAmount(sender, spawnName, amount);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            MessageManager.spawningDoesNotExist(sender, spawnName);
        }
    }

    public static void setSpawningRadiusAmount(CommandSender sender, String spawnName, String am) {
        File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
        if (!dataFile.exists()) return;
        int amount;
        try {
            amount = Integer.parseInt(am);
        } catch (NumberFormatException e) {
            MessageManager.wrongNum(sender);
            return;
        }
        FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
        if (mpgpDATA.contains("Spawning." + spawnName)) {
            mpgpDATA.set("Spawning." + spawnName + "." + "RadiusAmount", amount);
            try {
                mpgpDATA.save(dataFile);
                MessageManager.setSpawningRadiusAmount(sender, spawnName, amount);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            MessageManager.spawningDoesNotExist(sender, spawnName);
        }
    }

    public static void getSpawning(CommandSender sender) {
        List<String> spawningNames = mpgpDATAListUtil.getSpawningNames();
        StringBuilder spawningMessage = new StringBuilder("- ");
        String joinSpawningNames = String.join(", ", spawningNames);
        spawningMessage.append(joinSpawningNames);

        MessageManager.spawningNameList(sender, spawningMessage.toString());
    }
}