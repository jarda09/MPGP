package org.jarda.mpgp.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.logging.Level;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SuspiciousStewMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.jarda.mpgp.config.ConfigManager;

import io.papermc.paper.potion.SuspiciousEffectEntry;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;

public class LootManager {

    private static final MiniMessage MM = MiniMessage.miniMessage();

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
        if (tagsSection == null) {
            warn("The 'Tags' section is missing in the config.");
            return null;
        }

        List<String> tagLootTables = tagsSection.getStringList(loottableTag);
        if (tagLootTables.isEmpty()) {
            warn("Tag '" + loottableTag + "' does not exist or has no loot tables associated with it.");
            return null;
        }

        String selectedLootTable = tagLootTables.get(
                ThreadLocalRandom.current().nextInt(tagLootTables.size()));

        ConfigurationSection archaeologySection = ConfigManager.getConfig().getConfigurationSection("Archaeology");
        if (archaeologySection == null) {
            warn("The 'Archaeology' section is missing in the config.");
            return null;
        }

        ConfigurationSection lootTableSection = archaeologySection.getConfigurationSection(selectedLootTable);
        if (lootTableSection == null) {
            warn("Loot table '" + selectedLootTable + "' from tag '" + loottableTag
                    + "' does not exist in the config.");
            return null;
        }

        List<Map<?, ?>> items = lootTableSection.getMapList("Items");
        if (items.isEmpty()) {
            warn("Loot table '" + selectedLootTable + "' does not have any items.");
            return null;
        }

        List<Map<?, ?>> weightItems = new ArrayList<>();
        for (Map<?, ?> item : items) {
            int weight = Math.max(1, getInt(item, "weight", 1));
            for (int i = 0; i < weight; i++) {
                weightItems.add(item);
            }
        }

        Map<?, ?> selected = weightItems.get(ThreadLocalRandom.current().nextInt(weightItems.size()));
        return buildItem(selected, selectedLootTable);
    }

    private static ItemStack buildItem(Map<?, ?> def, String tableName) {
        try {
            String materialName = getString(def, "material", null);
            if (materialName == null) {
                warn("Item in loot table '" + tableName + "' does not have a 'material' key - skipping.");
                return null;
            }

            Material material = Material.matchMaterial(materialName);
            if (material == null || !material.isItem()) {
                warn("Unknown material '" + materialName + "' in loot table '" + tableName + "' - skipping.");
                return null;
            }

            int amount = rollRange(def.get("amount"), 1);
            amount = Math.max(1, Math.min(amount, material.getMaxStackSize()));

            ItemStack stack = new ItemStack(material, amount);
            ItemMeta meta = stack.getItemMeta();
            if (meta == null) {
                return stack;
            }

            applyName(meta, def);
            applyLore(meta, def);
            applyEnchantments(meta, def, tableName);
            applyFlags(meta, def, tableName);
            applyDurability(meta, def, material);

            if (def.containsKey("unbreakable")) {
                meta.setUnbreakable(getBoolean(def, "unbreakable", false));
            }
            if (def.containsKey("custom_model_data")) {
                meta.setCustomModelData(getInt(def, "custom_model_data", 0));
            }
            if (def.containsKey("glint")) {
                meta.setEnchantmentGlintOverride(getBoolean(def, "glint", false));
            }

            applyEffects(meta, def, tableName);

            stack.setItemMeta(meta);
            return stack;

        } catch (Exception e) {
            log(Level.SEVERE, "Error occurred while building item in loot table '" + tableName + "'", e);
            return null;
        }
    }

    private static void applyName(ItemMeta meta, Map<?, ?> def) {
        String name = getString(def, "name", null);
        if (name == null)
            return;

        meta.displayName(MM.deserialize(name).decoration(TextDecoration.ITALIC, false));
    }

    private static void applyLore(ItemMeta meta, Map<?, ?> def) {
        Object raw = def.get("lore");
        if (!(raw instanceof List<?> rawLore) || rawLore.isEmpty())
            return;

        List<Component> lore = new ArrayList<>();
        for (Object line : rawLore) {
            lore.add(MM.deserialize(String.valueOf(line)).decoration(TextDecoration.ITALIC, false));
        }
        meta.lore(lore);
    }

    private static void applyEnchantments(ItemMeta meta, Map<?, ?> def, String tableName) {
        if (!(def.get("enchantments") instanceof Map<?, ?> enchants))
            return;

        for (Map.Entry<?, ?> entry : enchants.entrySet()) {
            String enchantName = String.valueOf(entry.getKey()).toLowerCase(Locale.ROOT);
            NamespacedKey key = NamespacedKey.fromString(enchantName);

            Enchantment enchantment = (key == null) ? null
                    : RegistryAccess.registryAccess()
                            .getRegistry(RegistryKey.ENCHANTMENT)
                            .get(key);

            if (enchantment == null) {
                warn("Unknown enchant '" + enchantName + "' in loot table '" + tableName + "' - skipping.");
                continue;
            }

            int level = toInt(entry.getValue(), 1);
            meta.addEnchant(enchantment, level, true);
        }
    }

    private static void applyFlags(ItemMeta meta, Map<?, ?> def, String tableName) {
        if (!(def.get("flags") instanceof List<?> flags))
            return;

        for (Object flag : flags) {
            try {
                meta.addItemFlags(ItemFlag.valueOf(String.valueOf(flag).toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException e) {
                warn("Unknown item flag '" + flag + "' in loot table '" + tableName + "' - skipping.");
            }
        }
    }

    private static void applyDurability(ItemMeta meta, Map<?, ?> def, Material material) {
        if (!def.containsKey("durability") || !(meta instanceof Damageable damageable))
            return;

        double remaining = toDouble(def.get("durability"), 1.0);
        remaining = Math.max(0.0, Math.min(1.0, remaining));

        int max = material.getMaxDurability();
        if (max <= 0)
            return;

        damageable.setDamage((int) Math.round(max * (1.0 - remaining)));
    }

    private static void applyEffects(ItemMeta meta, Map<?, ?> def, String tableName) {
        if (!(def.get("effects") instanceof List<?> effects) || effects.isEmpty())
            return;

        for (Object raw : effects) {
            if (!(raw instanceof Map<?, ?> effectDef))
                continue;

            String typeName = getString(effectDef, "type", null);
            if (typeName == null) {
                warn("Effect missing 'type' key in loot table '" + tableName + "' - skipping.");
                continue;
            }

            PotionEffectType type = resolveEffect(typeName);
            if (type == null) {
                warn("Unknown potion effect '" + typeName + "' in loot table '" + tableName
                        + "' - use vanilla names (night_vision, jump_boost, ...).");
                continue;
            }

            int durationTicks = rollRange(effectDef.get("duration"), 10) * 20;
            int amplifier = getInt(effectDef, "amplifier", 0);

            if (meta instanceof SuspiciousStewMeta stewMeta) {
                stewMeta.addCustomEffect(SuspiciousEffectEntry.create(type, durationTicks), true);
            } else if (meta instanceof PotionMeta potionMeta) {
                potionMeta.addCustomEffect(new PotionEffect(type, durationTicks, amplifier), true);
            } else {
                warn("Item in loot table '" + tableName + "' has 'effects' but does not support them - ignoring.");
                return;
            }
        }
    }

    private static PotionEffectType resolveEffect(String name) {
        String normalized = name.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        NamespacedKey key = NamespacedKey.fromString(normalized);
        if (key == null)
            return null;

        return RegistryAccess.registryAccess()
                .getRegistry(RegistryKey.MOB_EFFECT)
                .get(key);
    }

    private static int rollRange(Object raw, int fallback) {
        if (raw == null)
            return fallback;

        if (raw instanceof List<?> range && range.size() >= 2) {
            int a = toInt(range.get(0), fallback);
            int b = toInt(range.get(1), fallback);
            return ThreadLocalRandom.current().nextInt(Math.min(a, b), Math.max(a, b) + 1);
        }
        return toInt(raw, fallback);
    }

    private static String getString(Map<?, ?> map, String key, String fallback) {
        Object value = map.get(key);
        return (value == null) ? fallback : String.valueOf(value);
    }

    private static int getInt(Map<?, ?> map, String key, int fallback) {
        return toInt(map.get(key), fallback);
    }

    private static boolean getBoolean(Map<?, ?> map, String key, boolean fallback) {
        Object value = map.get(key);
        return (value instanceof Boolean b) ? b : fallback;
    }

    private static int toInt(Object value, int fallback) {
        if (value instanceof Number n)
            return n.intValue();
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static double toDouble(Object value, double fallback) {
        if (value instanceof Number n)
            return n.doubleValue();
        try {
            return Double.parseDouble(String.valueOf(value).trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static void warn(String message) {
        ConfigManager.getPlugin().getLogger().warning(message);
    }

    private static void log(Level level, String message, Throwable throwable) {
        ConfigManager.getPlugin().getLogger().log(level, message, throwable);
    }
}