package org.jarda.mpgp.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Consumer;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SuspiciousStewMeta;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.jarda.mpgp.config.ConfigManager;

import io.papermc.paper.potion.SuspiciousEffectEntry;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;

public class LootManager {
    public static void getRandomAsync(String lootTableTag, Consumer<ItemStack> callback) {
        new BukkitRunnable() {
            @Override
            public void run() {
                ItemStack result = getRandomLootTable(lootTableTag);
                callback.accept(result);
            }
        }.runTaskAsynchronously(ConfigManager.getPlugin());
    }

    public static ItemStack getRandomLootTable(String loottableTag) {
        ConfigurationSection tagsSection = ConfigManager.getConfig().getConfigurationSection("Tags");
        List<String> tagLootTables = tagsSection.getStringList(loottableTag);
        String selectedLootTable = tagLootTables.get(new Random().nextInt(tagLootTables.size()));
        ConfigurationSection archaeologySection = ConfigManager.getConfig().getConfigurationSection("Archaeology");
        ConfigurationSection lootTableSection = archaeologySection.getConfigurationSection(selectedLootTable);
        List<String> items = lootTableSection.getStringList("Items");

        List<String> weightItems = new ArrayList<>();
        for (String item : items) {
            if (item.contains(":")) {
                String[] parts = item.split(":");
                int weight = Integer.parseInt(parts[0]);
                String itemName = parts[1];
                for (int i = 0; i < weight; i++) {
                    weightItems.add(itemName);
                }
            } else {
                weightItems.add(item);
            }
        }
        String selectedItem = weightItems.get(new Random().nextInt(weightItems.size()));
        return parseItem(selectedItem.toUpperCase().toString());
    }

    private static ItemStack parseItem(String itemString) {
        if (itemString.startsWith("SUSPICIOUS_STEW")) {
            return addEffect(itemString);
        }
        Material material = Material.getMaterial(itemString);
        int amount = 1;
        return new ItemStack(material, amount);
    }

    private static ItemStack addEffect(String itemString) {
        try {
            String effectInfo = itemString.split("-")[1];
            String effectType = effectInfo.substring(0, effectInfo.indexOf("("));
            String durationInfo = effectInfo.substring(effectInfo.indexOf("(") + 1, effectInfo.indexOf(")"));
            String[] duration = durationInfo.split(", ");

            int maxDuration = Integer.parseInt(duration[0].trim()) * 20;
            int minDuration = Integer.parseInt(duration[1].trim()) * 20;
            int durationTime = new Random().nextInt(maxDuration - minDuration + 20) + minDuration;

            NamespacedKey key = NamespacedKey.fromString(effectType.toLowerCase(Locale.ROOT));
            PotionEffectType type = RegistryAccess.registryAccess()
                    .getRegistry(RegistryKey.MOB_EFFECT)
                    .get(key);

            // ConfigManager.getPlugin().getLogger().info(
            // "Stew effect=" + effectType + " key=" + key + " duration=" + durationTime +
            // "t");
            /*
             * PotionEffectType type = switch (effectType.toLowerCase()) {
             * case "night_vision" -> PotionEffectType.NIGHT_VISION;
             * case "jump_boost" -> PotionEffectType.JUMP_BOOST;
             * case "weakness" -> PotionEffectType.WEAKNESS;
             * case "blindness" -> PotionEffectType.BLINDNESS;
             * case "poison" -> PotionEffectType.POISON;
             * case "saturation" -> PotionEffectType.SATURATION;
             * default -> null;
             * };
             */

            SuspiciousEffectEntry effectEntry = SuspiciousEffectEntry.create(type, durationTime);

            ItemStack stew = new ItemStack(Material.SUSPICIOUS_STEW);
            ItemMeta meta = stew.getItemMeta();
            if (meta instanceof SuspiciousStewMeta) {
                ((SuspiciousStewMeta) meta).addCustomEffect(effectEntry, true);
                stew.setItemMeta(meta);

            }
            return stew;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
