package org.jarda.mpgp.message;

import org.bukkit.command.CommandSender;

import net.kyori.adventure.text.minimessage.MiniMessage;

public class MessageManager {
        public static String prefix() {
                String prefix = "<dark_green>[<gold>MPGP<dark_green>] ";
                return prefix;
        }

        public static void lootTableListHead(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<green>LootTables:"));
        }

        public static void lootTableList(CommandSender sender, String lootTableMessage) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(" <dark_green>" + lootTableMessage));
        }

        public static void noPermissions(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix()
                                                + "<red>You do not have permissions to use this command!"));
        }

        public static void lootTableItemsListHead(CommandSender sender, String args) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<green>Items in LootTable: <Dark_Green>" + args));
        }

        public static void lootTableItemsList(CommandSender sender, String itemsMessage) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(" <yellow>" + itemsMessage));
        }

        public static void noWorldFound(CommandSender sender, String args) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<red>World named " + args + "not found"));
        }

        public static void pos1Msg(CommandSender sender, int x, int y, int z, String worldName) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(
                                                MessageManager.prefix() + "<green>First position set to X: <yellow>" + x
                                                                + "<green> Y: <yellow>"
                                                                + y + "<green> Z: <yellow>" + z
                                                                + "<green> in world: <yellow>" + worldName));
        }

        public static void pos2Msg(CommandSender sender, int x, int y, int z, String worldName) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<green>Second position set to X: <yellow>" + x
                                                + "<green> Y: <yellow>" + y + "<green> Z: <yellow>" + z
                                                + "<green> in world: <yellow>"
                                                + worldName));
        }

        public static void wrongWorld(CommandSender sender, String worldName) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<red>World <light_purple>" + worldName
                                                + "<red> not found"));
        }

        public static void wrongCoords(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<red>Invalid coordinates"));
        }

        public static void wrongUsage(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix()
                                                + "<red>Incorrect usage, please use <light_purple>/mpgp pos1/pos2<red> for players or <light_purple>/mpgp pos1/pos2 <x> <y> <z> <world><red> for console"));
        }

        public static void wrongListCmdUsage(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix()
                                                + "<red>Incorrect usage, please use <light_purple>/mpgp list <loot_table_name><red> to see items included in the loot table."));
        }

        public static void lootTableNotFound(CommandSender sender, String lootTable) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix()
                                                + "<red>Loot table <light_purple>" + lootTable + "<red> not found."));
        }

        public static void differentWorlds(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<red>Positions must be in the same world"));
        }

        public static void nullLoc(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix()
                                                + "<red>You must set bot positions, use <light_purple>/mpgp pos1<red> and <light_purple>/mpgp pos2"));
        }

        public static void savedRegion(CommandSender sender, String regionName, String defaultLootTable,
                        int defaultRefillPercent, int defaultRefillTime) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(
                                                MessageManager.prefix() + "<green>Region <yellow>" + regionName
                                                                + "<green> has been saved"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(
                                                "<green>With loot table tag: <yellow>" + defaultLootTable
                                                                + "<green>, refill time: <yellow>"
                                                                + defaultRefillTime
                                                                + "<green>, refill percent: <yellow>"
                                                                + defaultRefillPercent));
        }

        public static void removedRegion(CommandSender sender, String regionName) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(
                                                MessageManager.prefix() + "<green>Region <yellow>" + regionName
                                                                + "<green> has been removed"));
        }

        public static void regionDoesNotExist(CommandSender sender, String regionName) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(
                                                MessageManager.prefix() + "<red>Region <light_purple>" + regionName
                                                                + "<red> does not exist"));
        }

        public static void regionNameListHead(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<green>Created regions:"));
        }

        public static void regionNameList(CommandSender sender, String regionsMessage) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(" <yellow>" + regionsMessage));
        }

        public static void setRegionRefillTime(CommandSender sender, String regionName, int refillTime) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<green>Refill time for region <yellow>"
                                                + regionName
                                                + "<green> set to <yellow>" + refillTime + " <green>minutes"));
        }

        public static void wrongNum(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<red>Invalid number format"));
        }

        public static void setRegionRefillPercent(CommandSender sender, String regionName, int refillPercent) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<green>Refill percent for region <yellow>"
                                                + regionName
                                                + "<green> set to <yellow>" + refillPercent + "%"));
        }

        public static void tagsList(CommandSender sender, String tagsMessage) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<green>LootTable tags:"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(" <dark_green>" + tagsMessage));
        }

        public static void setRegionLootTable(CommandSender sender, String regionName, String lootTable) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<green>LootTable for region <yellow>"
                                                + regionName
                                                + "<green> set to <yellow>" + lootTable));
        }

        public static void wrongSetLootTable(CommandSender sender, String lootTable) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(
                                                MessageManager.prefix() + "<red>LootTable <light_purple>" + lootTable
                                                                + "<red> is not exist"));
        }

        public static void refillRegionStart(CommandSender sender, String regionName) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<Green>Region <yellow>" + regionName
                                                + "<green> has started refilling"));
        }

        public static void refillRegionEnd(CommandSender sender, String regionName) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<Green>Region <yellow>" + regionName
                                                + "<green> has been successfully refilled"));
        }

        public static void spawningRemoved(CommandSender sender, String spawnName) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<green>Spawn area <yellow>" + spawnName
                                                + "<green> has been removed"));
        }

        public static void spawningDoesNotExist(CommandSender sender, String spawnName) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<red>Spawnig point <light_purple>" + spawnName
                                                + "<red> does not exist"));
        }

        public static void nullLoc1(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix()
                                                + "<red>You must set position 1, use <light_purple>/mpgp pos1<red> (+ coords)"));
        }

        public static void savedSpawning(CommandSender sender, String spawningName, String entityType,
                        int defaultSpawnTime,
                        int defaultSpawnRadius, int defaultSpawnAmount, int defaultSpawnRadiusAmount) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<green>Spawn area <yellow>" + spawningName
                                                + "<green> has been saved"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<green>With entity: <yellow>" + entityType
                                                + "<green>, respawn time: <yellow>"
                                                + defaultSpawnTime + "<green>, checking radius: <yellow>"
                                                + defaultSpawnRadius
                                                + "<green>, spawn amount: <yellow>" + defaultSpawnAmount
                                                + "<green>, radius amount: <yellow>"
                                                + defaultSpawnRadiusAmount));
        }

        public static void wrongEntity(CommandSender sender, String entity) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<red>Entity <light_purple>" + entity
                                                + "<red> does not exist"));
        }

        public static void spawningNameList(CommandSender sender, String spawningMessage) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<green>Created spawning points:"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(" <yellow>" + spawningMessage));
        }

        public static void entitiesSpawned(CommandSender sender, int num, String entity) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<green>Spawned <yellow>" + num + "× "
                                                + entity));
        }

        public static void reload(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<green>MPGP reloaded"));
        }

        public static void setSpawningEntity(CommandSender sender, String spawnName, String entity) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<green>Entity in spawning point <yellow>"
                                                + spawnName
                                                + " <green>set to <yellow>" + entity));
        }

        public static void setSpawningRespawnTime(CommandSender sender, String spawnName, int respawnTime) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<green>Respawn time for spawning point <yellow>"
                                                + spawnName
                                                + " <green>set to <yellow>" + respawnTime + "<green> minutes"));
        }

        public static void setSpawningRadius(CommandSender sender, String spawnName, int radius) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<green>Radius for spawning point <yellow>"
                                                + spawnName
                                                + " <green>set to <yellow>" + radius + "<green> blocks"));
        }

        public static void setSpawningSpawnAmount(CommandSender sender, String spawnName, int amount) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<green>Spawn amount for spawning point <yellow>"
                                                + spawnName
                                                + " <green>set to <yellow>" + amount));
        }

        public static void setSpawningRadiusAmount(CommandSender sender, String spawnName, int amount) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix()
                                                + "<green>Radius amount for spawning point <yellow>" + spawnName
                                                + " <green>set to <yellow>" + amount));
        }

        public static void helpRegion(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<green>Region commands:"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp region create <region_name> <white>- <green>Creates a new region"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp region delete <region_name> <white>- <green>Deletes the region"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp region refill <region_name> <white>- <green>Refills the region"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp region edit <region_name> lootTable <value> <white>- <green>Sets the loot table tag used to select items for the region"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp region edit <region_name> refill% <value> <white>- <green>Sets the probability of each block being refilled (in percent)"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp region edit <region_name> refillTime <value> <white>- <green>Sets the time interval between region refills (in minutes)"));
        }

        public static void helpSpawning(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<green>Spawning commands:"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp spawning create <spawning_point_name> <entity_type> <white>- <green>Creates a new spawning point"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp spawning delete <spawning_point_name> <white>- <green>Deletes the spawning point"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp spawning spawn <spawning_point_name> <white>- <green>Spawns the entities immediately"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp spawning edit <spawning_point_name> entity <value> <white>- <green>Sets the type of entity that will be spawned"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp spawning edit <spawning_point_name> respawnTime <value> <white>- <green>Sets the time interval between respawns (in minutes)"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp spawning edit <spawning_point_name> radius <value> <white>- <green>Sets the radius around the center (pos1) where entities spawn"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp spawning edit <spawning_point_name> spawnAmount <value> <white>- <green>Sets how many entities spawn at once"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp spawning edit <spawning_point_name> radiusAmount <value> <white>- <green>Sets the maximum number of entities of the same type within the radius"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp spawning edit <spawning_point_name> loot add <white>- <green>Adds the item in your main hand as loot"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp spawning edit <spawning_point_name> loot add default <white>- <green>Adds the vanilla loot table"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp spawning edit <spawning_point_name> loot list <white>- <green>Lists all loot of the spawning point's entity"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp spawning edit <spawning_point_name> loot delete <number> <white>- <green>Removes the loot with the given number from the list"));
        }

        public static void help(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix() + "<green>MPGP commands:"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp pos1 <white>- <green>Sets position 1 to your location"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp pos2 <white>- <green>Sets position 2 to your location"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp list <white>- <green>List all loot tables, created regions and spawning points"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp list <loot_table_name> <white>- <green>List items in a specific loot table"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp reload <white>- <green>Reloads the configuration"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp help <white>- <green>Shows all MPGP commands"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp help region <white>- <green>Shows region commands"));
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize("<gold>| <yellow>/mpgp help spawning <white>- <green>Shows spawning commands"));
        }

        public static void wrongSpawningCreateCmdUsage(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix()
                                                + "<red>Incorrect usage, please use <light_purple>/mpgp spawning create <spawning_point_name> <entity_type><red>."));
        }

        public static void noDots(CommandSender sender) {
                sender.sendMessage(MiniMessage.miniMessage()
                                .deserialize(MessageManager.prefix()
                                                + "<red>Name cannot contain dots."));
        }
}