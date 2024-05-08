package org.jarda.mpgp.event;

import java.io.File;
import java.util.Random;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BrushableBlock;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.scheduler.BukkitRunnable;
import org.jarda.mpgp.config.ConfigManager;
import org.jarda.mpgp.message.MessageManager;
import org.jarda.mpgp.util.LootManager;

public class ArchRegion {
    
    public static void refillAsync (CommandSender sender, String regionName) {
        new BukkitRunnable() {
            @Override
            public void run() {
                File dataFile = new File(ConfigManager.getPlugin().getDataFolder(), "mpgpDATA.yml");
                if (!dataFile.exists()) return;
            
                FileConfiguration mpgpDATA = YamlConfiguration.loadConfiguration(dataFile);
                refill(sender, regionName, mpgpDATA);
            }
        }.runTaskAsynchronously(ConfigManager.getPlugin());
    }

    public static void refill(CommandSender sender, String regionName, FileConfiguration mpgpDATA) {
        if (mpgpDATA.contains("Regions." + regionName)) {
            String basePath = "Regions." + regionName + ".";
            int x1 = mpgpDATA.getInt(basePath + "x1");
            int x2 = mpgpDATA.getInt(basePath + "x2");
            int y1 = mpgpDATA.getInt(basePath + "y1");
            int y2 = mpgpDATA.getInt(basePath + "y2");
            int z1 = mpgpDATA.getInt(basePath + "z1");
            int z2 = mpgpDATA.getInt(basePath + "z2");
            int maxX = Math.max(x1, x2);
            int minX = Math.min(x1, x2);
            int maxY = Math.max(y1, y2);
            int minY = Math.min(y1, y2);
            int maxZ = Math.max(z1, z2);
            int minZ = Math.min(z1, z2);
            String worldName = mpgpDATA.getString(basePath + "World");
            World world = Bukkit.getWorld(worldName);
            int refillPercent = mpgpDATA.getInt(basePath + "Refill%");

            String lootTable = mpgpDATA.getString(basePath + "LootTable");

            MessageManager.refillRegionStart(sender, regionName);

            new BukkitRunnable() {
                int x = minX;
                int y = minY;
                int z = minZ;
                @Override
                public void run() {
                    for (int i = 0; i < 1000; i++) {
                        if (y > maxY) {
                            MessageManager.refillRegionEnd(sender, regionName);
                            cancel();
                            return;
                        }
    
                        Block block = world.getBlockAt(x, y, z);
                        processBlock(block, refillPercent, lootTable);
                        
                        x++;
                        if (x > maxX) {
                            x = minX;
                            z++;
                            if (z > maxZ) {
                                z = minZ;
                                y++;
                            }
                        }
                    }
                }
            }.runTaskTimer(ConfigManager.getPlugin(), 1L, 1L);
        } else {
            MessageManager.regionDoesNotExist(sender, regionName);
            return;
        }
    }

    private static void processBlock(Block block, int refillPercent, String lootTable) {
        switch (block.getType()) {
            case SUSPICIOUS_SAND:
                block.setType(Material.SAND);
                break;
            case SUSPICIOUS_GRAVEL:
                block.setType(Material.GRAVEL);
                break;
            default:
                break;
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                LootManager.getRandomAsync(lootTable, item -> {
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            int refillChance = new Random().nextInt(100);
                            if (refillChance <= refillPercent) {
                                switch (block.getType()) {
                                    case SAND:
                                        block.setType(Material.SUSPICIOUS_SAND);
                                        if (block.getState() instanceof BrushableBlock) {
                                            BrushableBlock brushableBlock = (BrushableBlock) block.getState();
                                            brushableBlock.setItem(item);
                                            brushableBlock.update();
                                        }
                                        break;
                                    case GRAVEL:
                                        block.setType(Material.SUSPICIOUS_GRAVEL);
                                        if (block.getState() instanceof BrushableBlock) {
                                            BrushableBlock brushableBlock = (BrushableBlock) block.getState();
                                            brushableBlock.setItem(item);
                                            brushableBlock.update();
                                        }
                                        break;
                                    default:
                                        break;
                                }
                            }
                        }
                    }.runTask(ConfigManager.getPlugin());
                });
            }
        }.runTaskAsynchronously(ConfigManager.getPlugin());
    }
}
