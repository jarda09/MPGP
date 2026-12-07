package org.jarda.mpgp.event;

import java.util.ArrayList;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jarda.mpgp.config.ConfigManager;
import org.jarda.mpgp.config.DataConfig;
import org.jarda.mpgp.message.MessageManager;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

public class SpawningLoot {

    public static final String DEFAULT = "default";
    private static final String LOOT = "Loot";

    public record LootEntry(ItemStack item) {
        public boolean isDefault() {
            return item == null;
        }
    }

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final Map<String, List<LootEntry>> cache = new ConcurrentHashMap<>();
    private static volatile NamespacedKey spawningKey;

    public static NamespacedKey key() {
        if (spawningKey == null)
            spawningKey = new NamespacedKey(ConfigManager.getPlugin(), "spawning");
        return spawningKey;
    }

    // ==================== msg manager ====================

    public static void add(CommandSender sender, String name) {
        if (!(sender instanceof Player player)) {
            send(sender, "<red>Only a player can add loot from their hand.");
            return;
        }

        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.getType().isAir()) {
            send(sender, "<red>You must hold an item in your main hand.");
            return;
        }

        if (addEntry(sender, name, Base64.getEncoder().encodeToString(hand.serializeAsBytes()))) {
            int number = getLoot(name).size();
            sender.sendMessage(MM.deserialize(MessageManager.prefix() + "<green>Added loot <white>#"
                    + number + "</white>: ").append(hand.displayName()));
        }
    }

    public static void addDefault(CommandSender sender, String name) {
        if (addEntry(sender, name, DEFAULT)) {
            int number = getLoot(name).size();
            send(sender, MessageManager.prefix() + "<green>Added loot <white>#" + number
                    + "</white>: <gray>default <green>(vanilla loot table)");
        }
    }

    public static void list(CommandSender sender, String name) {
        if (DataConfig.loadSpawning(sender, name) == null)
            return;

        List<LootEntry> loot = getLoot(name);
        send(sender, MessageManager.prefix() + "<green>Loot of spawning point <yellow>" + name + "<green>:");

        if (loot.isEmpty()) {
            send(sender, "<gray>No loot - the mob drops nothing.");
            return;
        }

        for (int i = 0; i < loot.size(); i++) {
            LootEntry entry = loot.get(i);
            Component line = MM.deserialize("<gold>| <yellow>" + (i + 1) + ". ");
            if (entry.isDefault()) {
                line = line.append(MM.deserialize("<gray>default <white>- <green>vanilla loot table"));
            } else {
                line = line.append(entry.item().displayName())
                        .append(Component.text(" x" + entry.item().getAmount()));
            }
            sender.sendMessage(line);
        }

        send(sender, "<gray>On death, all loot above is dropped together.");
    }

    public static void delete(CommandSender sender, String name, String numberArg) {
        int number;
        try {
            number = Integer.parseInt(numberArg.trim());
        } catch (NumberFormatException e) {
            MessageManager.wrongNum(sender);
            return;
        }

        synchronized (DataConfig.class) {
            deleteLocked(sender, name, number);
        }
    }

    private static void deleteLocked(CommandSender sender, String name, int number) {
        FileConfiguration data = DataConfig.loadSpawning(sender, name);
        if (data == null)
            return;

        String path = DataConfig.spawningPath(name) + LOOT;
        List<String> loot = readList(data, path);
        if (number < 1 || number > loot.size()) {
            send(sender, "<red>Loot #" + number + " does not exist. Use /mpgp spawning edit "
                    + name + " loot list.");
            return;
        }

        loot.remove(number - 1);
        data.set(path, loot);
        if (!DataConfig.saveData(data))
            return;

        cache.remove(name);
        send(sender, MessageManager.prefix() + "<green>Removed loot <white>#" + number
                + "<green> from <yellow>" + name + "<green>.");
    }

    // ==================== for listener ====================

    public static List<LootEntry> getLoot(String name) {
        List<LootEntry> cached = cache.get(name);
        if (cached != null)
            return cached;

        synchronized (DataConfig.class) {
            cached = cache.get(name);
            if (cached != null)
                return cached;

            List<LootEntry> loot = new ArrayList<>();
            for (String s : readList(DataConfig.loadData(), DataConfig.spawningPath(name) + LOOT)) {
                if (s.equalsIgnoreCase(DEFAULT)) {
                    loot.add(new LootEntry(null));
                    continue;
                }
                try {
                    loot.add(new LootEntry(ItemStack.deserializeBytes(Base64.getDecoder().decode(s))));
                } catch (Exception e) {
                    ConfigManager.getPlugin().getLogger().log(Level.WARNING,
                            "Invalid loot item in spawning point '" + name + "' - skipping.", e);
                }
            }

            cache.put(name, loot);
            return loot;
        }
    }

    public static void clearCache() {
        cache.clear();
    }

    // ==================== utils ====================

    private static boolean addEntry(CommandSender sender, String name, String value) {
        synchronized (DataConfig.class) {
            return addEntryLocked(sender, name, value);
        }
    }

    private static boolean addEntryLocked(CommandSender sender, String name, String value) {
        FileConfiguration data = DataConfig.loadSpawning(sender, name);
        if (data == null)
            return false;

        String path = DataConfig.spawningPath(name) + LOOT;
        List<String> loot = readList(data, path);
        loot.add(value);
        data.set(path, loot);
        if (!DataConfig.saveData(data))
            return false;

        cache.remove(name);
        return true;
    }

    private static List<String> readList(FileConfiguration data, String path) {
        if (!data.contains(path))
            return new ArrayList<>(List.of(DEFAULT));
        return new ArrayList<>(data.getStringList(path));
    }

    private static void send(CommandSender sender, String message) {
        sender.sendMessage(MM.deserialize(message));
    }
}