package org.jarda.mpgp.event;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BrushableBlock;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.jarda.mpgp.config.ConfigManager;
import org.jarda.mpgp.config.DataConfig;
import org.jarda.mpgp.message.MessageManager;
import org.jarda.mpgp.util.LootManager;
import org.jarda.mpgp.util.LootTableUtil;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;

public class ArchRegion {

    private static final long TICK_BUDGET_NS = 2_000_000;
    private static final Set<String> running = ConcurrentHashMap.newKeySet();

    private record Bounds(int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
    }

    private static final Queue<Runnable> queue = new ConcurrentLinkedQueue<>();
    private static final AtomicBoolean busy = new AtomicBoolean(false);
    private static final boolean FOLIA = isFolia();

    private static boolean isFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public static void refillAsync(CommandSender sender, String regionName) {
        Bukkit.getAsyncScheduler().runNow(ConfigManager.getPlugin(), t -> {
            if (!DataConfig.getDataFile().exists())
                return;

            FileConfiguration mpgpDATA = DataConfig.loadData();
            Bukkit.getGlobalRegionScheduler().execute(ConfigManager.getPlugin(),
                    () -> refill(sender, regionName, mpgpDATA));
        });
    }

    public static void refill(CommandSender sender, String regionName, FileConfiguration mpgpDATA) {
        String basePath = "Regions." + regionName + ".";
        if (!mpgpDATA.contains("Regions." + regionName)) {
            MessageManager.regionDoesNotExist(sender, regionName);
            return;
        }

        World world = Bukkit.getWorld(mpgpDATA.getString(basePath + "World", ""));
        if (world == null) {
            ConfigManager.getPlugin().getLogger().warning(
                    "World of region '" + regionName + "' is not loaded - skipping refill.");
            return;
        }

        String lootTable = mpgpDATA.getString(basePath + "LootTable");
        if (lootTable == null || !LootTableUtil.getTagsList().contains(lootTable)) {
            ConfigManager.getPlugin().getLogger().warning("Region '" + regionName
                    + "' uses unknown loot table tag '" + lootTable + "' - skipping refill.");
            return;
        }

        if (!running.add(regionName)) {
            if (ConfigManager.isDebugMode())
                ConfigManager.getPlugin().getLogger().info(
                        "Refill of '" + regionName + "' is still running - skipping this cycle.");
            return;
        }

        int x1 = mpgpDATA.getInt(basePath + "x1"), x2 = mpgpDATA.getInt(basePath + "x2");
        int y1 = mpgpDATA.getInt(basePath + "y1"), y2 = mpgpDATA.getInt(basePath + "y2");
        int z1 = mpgpDATA.getInt(basePath + "z1"), z2 = mpgpDATA.getInt(basePath + "z2");
        Bounds b = new Bounds(Math.min(x1, x2), Math.max(x1, x2),
                Math.min(y1, y2), Math.max(y1, y2),
                Math.min(z1, z2), Math.max(z1, z2));
        int refillPercent = mpgpDATA.getInt(basePath + "Refill%");

        List<int[]> chunks = new ArrayList<>();
        for (int cx = b.minX() >> 4; cx <= b.maxX() >> 4; cx++)
            for (int cz = b.minZ() >> 4; cz <= b.maxZ() >> 4; cz++)
                chunks.add(new int[] { cx, cz });

        Runnable start = () -> {
            if (!ConfigManager.isQuietMode() || ConfigManager.isDebugMode()) {
                MessageManager.refillRegionStart(sender, regionName);
            }

            processNextChunk(world, chunks.iterator(), b, refillPercent, lootTable, () -> {
                running.remove(regionName);
                if (!ConfigManager.isQuietMode() || ConfigManager.isDebugMode()) {
                    MessageManager.refillRegionEnd(sender, regionName);
                }
                if (!FOLIA) {
                    busy.set(false);
                    startNext();
                }
            });
        };

        if (FOLIA) {
            start.run();
        } else {
            queue.add(start);
            startNext();
        }
    }

    private static void startNext() {
        if (!busy.compareAndSet(false, true))
            return;

        Runnable next = queue.poll();
        if (next == null) {
            busy.set(false);
            // something may have been added between poll() and set(false)
            if (!queue.isEmpty())
                startNext();
            return;
        }
        next.run();
    }

    private static void processNextChunk(World world, Iterator<int[]> chunks, Bounds b,
            int refillPercent, String lootTable, Runnable onDone) {
        if (!chunks.hasNext()) {
            onDone.run();
            return;
        }

        int[] c = chunks.next();
        Plugin plugin = ConfigManager.getPlugin();

        world.getChunkAtAsync(c[0], c[1]).thenAccept(chunk -> {
            int fromX = Math.max(b.minX(), c[0] << 4), toX = Math.min(b.maxX(), (c[0] << 4) + 15);
            int fromZ = Math.max(b.minZ(), c[1] << 4), toZ = Math.min(b.maxZ(), (c[1] << 4) + 15);

            Bukkit.getRegionScheduler().runAtFixedRate(plugin, world, c[0], c[1], new Consumer<ScheduledTask>() {
                int x = fromX, y = b.minY(), z = fromZ;
                boolean ticketAdded = false;

                @Override
                public void accept(ScheduledTask task) {
                    if (!ticketAdded) {
                        chunk.addPluginChunkTicket(plugin);
                        ticketAdded = true;
                    }

                    long deadline = System.nanoTime() + TICK_BUDGET_NS;
                    int counter = 0;

                    while (y <= b.maxY()) {
                        try {
                            processBlock(chunk.getBlock(x & 15, y, z & 15), refillPercent, lootTable);
                        } catch (Exception e) {
                            plugin.getLogger().log(Level.WARNING,
                                    "Error while refilling block at " + x + " " + y + " " + z, e);
                        }
                        x++;
                        if (x > toX) {
                            x = fromX;
                            z++;
                            if (z > toZ) {
                                z = fromZ;
                                y++;
                            }
                        }

                        if ((++counter & 63) == 0 && System.nanoTime() > deadline)
                            return;
                    }

                    task.cancel();
                    chunk.removePluginChunkTicket(plugin);
                    processNextChunk(world, chunks, b, refillPercent, lootTable, onDone);
                }
            }, 1L, 1L);
        }).exceptionally(ex -> {
            plugin.getLogger().log(Level.WARNING, "Failed to load chunk for refill", ex);
            processNextChunk(world, chunks, b, refillPercent, lootTable, onDone);
            return null;
        });
    }

    private static void processBlock(Block block, int refillPercent, String lootTable) {
        Material base;
        switch (block.getType()) {
            case SAND, SUSPICIOUS_SAND -> base = Material.SAND;
            case GRAVEL, SUSPICIOUS_GRAVEL -> base = Material.GRAVEL;
            default -> {
                return;
            }
        }

        boolean fill = ThreadLocalRandom.current().nextInt(100) < refillPercent;
        ItemStack item = fill ? LootManager.getRandomLootTable(lootTable) : null;

        if (item == null) {
            if (block.getType() != base)
                block.setType(base, false);
            return;
        }

        block.setType(base == Material.SAND ? Material.SUSPICIOUS_SAND : Material.SUSPICIOUS_GRAVEL, false);
        if (block.getState() instanceof BrushableBlock brushable) {
            brushable.setItem(item);
            brushable.update(false, false);
        }
    }
}
