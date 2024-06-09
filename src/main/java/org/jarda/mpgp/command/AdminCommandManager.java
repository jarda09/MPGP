package org.jarda.mpgp.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.util.StringUtil;
import org.jarda.mpgp.config.ConfigManager;
import org.jarda.mpgp.config.DataConfig;
import org.jarda.mpgp.event.ArchRegion;
import org.jarda.mpgp.event.EntitySpawning;
import org.jarda.mpgp.event.RegionPositions;
import org.jarda.mpgp.message.MessageManager;
import org.jarda.mpgp.util.LootTableUtil;

public class AdminCommandManager implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        command.getName().equalsIgnoreCase("mpgp");
        if (args.length == 0) return false;
        if (args.length >= 1) {
            if (sender.hasPermission("mpgp.admin")) {
                switch (args[0].toLowerCase()) {
                    case "spawning":
                        switch (args[1].toLowerCase()) {
                            case "create":
                                if (args.length != 4) return false;
                                DataConfig.registrationSpawning(sender, args[2], args[3].toUpperCase());
                                break;
                            case "delete":
                                if (args.length != 3) return false;
                                DataConfig.spawnDelete(sender, args[2]);
                                break;
                            case "spawn":
                                if (args.length != 3) return false;
                                EntitySpawning.spawningAsyc(sender, args[2]);
                                break;
                            case "edit":
                                if (args.length != 5) return false;
                                switch (args[3].toLowerCase()) {
                                    case "entity":
                                        DataConfig.setSpawningEntity(sender, args[2], args[4].toUpperCase());
                                        break;
                                    case "respawntime":
                                        DataConfig.setSpawningRespawnTime(sender, args[2], args[4]);
                                        break;
                                    case "radius":
                                        DataConfig.setSpawningRadius(sender, args[2], args[4]);
                                        break;
                                    case "spawnamount":
                                        DataConfig.setSpawningSpawnAmount(sender, args[2], args[4]);
                                        break;
                                    case "radiusamount":
                                        DataConfig.setSpawningRadiusAmount(sender, args[2], args[4]);
                                        break;
                                    default:
                                        return false;
                                }
                                break;
                            default:
                                return false;
                        }
                        break;
                    case "region":
                        switch (args[1].toLowerCase()) {
                            case "create":
                                if (args.length != 3) return false;
                                DataConfig.registrationRegions(sender, args[2]);
                                break;
                            case "delete":
                                if (args.length != 3) return false;
                                DataConfig.removeRegion(sender, args[2]);
                                break;
                            case "refill":
                                if (args.length != 3) return false;
                                ArchRegion.refillAsync(sender, args[2]);
                                break;
                            case "edit":
                                if (args.length != 5) return false;
                                switch (args[3].toLowerCase()) {
                                    case "refilltime":
                                        DataConfig.setRefillTime(sender, args[2], args[4]);
                                        break;
                                    case "refill%":
                                        DataConfig.setRefillPercent(sender, args[2], args[4]);
                                        break;
                                    case "loottable":
                                        DataConfig.setLootTable(sender, args[2], args[4]);
                                        break;
                                    default:
                                        return false;
                                }
                                break;
                            default:
                                return false;
                        }
                        break;
                    case "pos1":
                        RegionPositions.setPositions(sender, args, true);
                        break;
                    case "pos2":
                        RegionPositions.setPositions(sender, args, false);
                        break;
                    case "reload":
                        ConfigManager.reload(sender);
                        break;
                    case "list":
                        switch (args.length) {
                            case 1:
                                ConfigManager.getLootTables(sender);
                                ConfigManager.getTagsList(sender);
                                DataConfig.getRegions(sender);
                                DataConfig.getSpawning(sender);
                                break;
                            case 2:
                                ConfigManager.getLootTablesItems(sender, args[1]);
                                break;
                            default:
                                break;
                        }
                        break;
                    default:
                        return false;
                }
            } else {
                MessageManager.noPermissions(sender);
            }
            return true;
        }
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        List<String> completions = new ArrayList<>();
        if (!(sender.hasPermission("mpgp.admin"))) return completions;
        if (command.getName().equalsIgnoreCase("mpgp")) {
            switch (args.length) {
                case 1:
                    completions.add("pos1");
                    completions.add("pos2");
                    completions.add("list");
                    completions.add("reload");
                    completions.add("region");
                    completions.add("spawning");
                    break;
                case 2:
                    switch (args[0].toLowerCase()) {
                        case "region":
                            completions.add("create");
                            completions.add("edit");
                            completions.add("delete");
                            completions.add("refill");
                            break;
                        case "list":
                            List<String> lootTableNames = LootTableUtil.getLootTableNames();
                            for (String lootTableName : lootTableNames) {
                                completions.add(lootTableName);
                            }
                            StringUtil.copyPartialMatches(args[1], completions, new ArrayList<>());
                            break;
                        case "spawning":
                            completions.add("create");
                            completions.add("delete");
                            completions.add("spawn");
                            completions.add("edit");
                            break;
                        default:
                            break;
                    }
                    break;
                case 3:
                    switch (args[0].toLowerCase()) {
                        case "region":
                            switch (args[1].toLowerCase()) {
                                case "edit":
                                case "delete":
                                case "refill":
                                    List<String> regionNames = DataConfig.getMpgpDATAListUtil().getRegionNames();
                                    for (String regionName : regionNames) {
                                        completions.add(regionName);
                                    }
                                    StringUtil.copyPartialMatches(args[2], completions, new ArrayList<>());
                                    break;
                                default:
                                    break;
                            }
                            break;
                        case "spawning":
                            switch (args[1].toLowerCase()) {
                                case "edit":
                                case "delete":
                                case "spawn":
                                    List<String> spawningNames = DataConfig.getMpgpDATAListUtil().getSpawningNames();
                                    for (String spawningName : spawningNames) {
                                        completions.add(spawningName);
                                    }
                                    StringUtil.copyPartialMatches(args[2], completions, new ArrayList<>());
                                    break;
                                default:
                                    break;
                            }
                            break;
                        default:
                            break;
                    }
                case 4:
                    if (args.length != 4) return completions;
                    switch (args[0].toLowerCase()) {
                        case "region":
                            switch (args[1].toLowerCase()) {
                                case "edit":
                                    completions.add("refillTime");
                                    completions.add("refill%");
                                    completions.add("lootTable");
                                    StringUtil.copyPartialMatches(args[3], completions, new ArrayList<>());
                                    break;
                                default:
                                    break;
                            }
                            break;
                        case "spawning":
                            switch (args[1].toLowerCase()) {
                                case "edit":
                                    completions.add("entity");
                                    completions.add("respawnTime");
                                    completions.add("radius");
                                    completions.add("spawnAmount");
                                    completions.add("radiusAmount");
                                    StringUtil.copyPartialMatches(args[3], completions, new ArrayList<>());
                                    break;
                                default:
                                    break;
                            }
                            break;
                        default:
                            break;
                    }
                    break;
                case 5:
                    switch (args[3].toLowerCase()) {
                        case "loottable":/*
                            List<String> lootTableNames = LootTableUtil.getLootTableNames();
                            for (String lootTableName : lootTableNames) {
                                completions.add(lootTableName);
                            }*/
                            List<String> lootTableTags = LootTableUtil.getTagsList();
                            for (String lootTableTag : lootTableTags) {
                                completions.add(lootTableTag);
                            }
                            StringUtil.copyPartialMatches(args[4], completions, new ArrayList<>());
                            break;
                        default:
                            break;
                    }
                default:
                    break;
            }
        }
        Collections.sort(completions);
        return completions;
    }
}