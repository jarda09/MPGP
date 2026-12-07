package org.jarda.mpgp.event;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jarda.mpgp.message.MessageManager;

public class RegionPositions {
    private static final Map<UUID, Location> pos1 = new ConcurrentHashMap<>();
    private static final Map<UUID, Location> pos2 = new ConcurrentHashMap<>();

    public static void setPositions(CommandSender sender, String[] args, boolean isPos1) {
        UUID uuid = sender instanceof Player ? ((Player) sender).getUniqueId()
                : UUID.fromString("00000000-0000-0000-0000-000000000000");
        if (sender instanceof Player && args.length == 1) {
            Player player = (Player) sender;
            int x = player.getLocation().getBlockX();
            int y = player.getLocation().getBlockY();
            int z = player.getLocation().getBlockZ();
            World world = player.getWorld();
            String worldName = world.getName().toString();
            Location location = new Location(world, x, y, z);
            if (isPos1) {
                pos1.put(uuid, location);
                MessageManager.pos1Msg(sender, x, y, z, worldName);
            } else {
                pos2.put(uuid, location);
                MessageManager.pos2Msg(sender, x, y, z, worldName);
            }
        } else if (args.length == 5) {
            try {
                int x = Integer.parseInt(args[1]);
                int y = Integer.parseInt(args[2]);
                int z = Integer.parseInt(args[3]);
                String worldName = args[4];
                World world = Bukkit.getWorld(worldName);
                if (world == null) {
                    MessageManager.wrongWorld(sender, worldName);
                    return;
                }
                Location location = new Location(world, x, y, z);
                if (isPos1) {
                    pos1.put(uuid, location);
                    MessageManager.pos1Msg(sender, x, y, z, worldName);
                } else {
                    pos2.put(uuid, location);
                    MessageManager.pos2Msg(sender, x, y, z, worldName);
                }
            } catch (NumberFormatException e) {
                MessageManager.wrongCoords(sender);
            }
        } else {
            MessageManager.wrongUsage(sender);
        }
    }

    public static Location getPosition1(UUID uuid) {
        return pos1.get(uuid);
    }

    public static Location getPosition2(UUID uuid) {
        return pos2.get(uuid);
    }
}
