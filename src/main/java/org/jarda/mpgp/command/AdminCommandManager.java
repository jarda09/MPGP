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
        if (args.length == 0)
            return false;
        if (args.length >= 1) {
            if (sender.hasPermission("mpgp.admin")) {
                switch (args[0].toLowerCase()) {
                    case "spawning":
                        switch (args[1].toLowerCase()) {
                            case "create":
                                if (args.length != 4)
                                    return false;
                                DataConfig.registrationSpawning(sender, args[2], args[3].toUpperCase());
                                break;
                            case "delete":
                                if (args.length != 3)
                                    return false;
                                DataConfig.spawnDelete(sender, args[2]);
                                break;
                            case "spawn":
                                if (args.length != 3)
                                    return false;
                                EntitySpawning.spawningAsyc(sender, args[2]);
                                break;
                            case "edit":
                                if (args.length != 5)
                                    return false;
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
                                if (args.length != 3)
                                    return false;
                                DataConfig.registrationRegions(sender, args[2]);
                                break;
                            case "delete":
                                if (args.length != 3)
                                    return false;
                                DataConfig.removeRegion(sender, args[2]);
                                break;
                            case "refill":
                                if (args.length != 3)
                                    return false;
                                ArchRegion.refillAsync(sender, args[2]);
                                break;
                            case "edit":
                                if (args.length != 5)
                                    return false;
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
                                MessageManager.wrongListCmdUsage(sender);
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
        List<String> options = new ArrayList<>();
        if (!(sender.hasPermission("mpgp.admin")))
            return options;
        if (command.getName().equalsIgnoreCase("mpgp")) {
            switch (args.length) {
                case 1:
                    options.add("pos1");
                    options.add("pos2");
                    options.add("list");
                    options.add("reload");
                    options.add("region");
                    options.add("spawning");
                    break;
                case 2:
                    switch (args[0].toLowerCase()) {
                        case "region":
                            options.add("create");
                            options.add("edit");
                            options.add("delete");
                            options.add("refill");
                            break;
                        case "list":
                            List<String> lootTableNames = LootTableUtil.getLootTableNames();
                            for (String lootTableName : lootTableNames) {
                                options.add(lootTableName);
                            }
                            break;
                        case "spawning":
                            options.add("create");
                            options.add("delete");
                            options.add("spawn");
                            options.add("edit");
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
                                        options.add(regionName);
                                    }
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
                                        options.add(spawningName);
                                    }
                                    break;
                                default:
                                    break;
                            }
                            break;
                        default:
                            break;
                    }
                    break;
                case 4:
                    switch (args[0].toLowerCase()) {
                        case "region":
                            switch (args[1].toLowerCase()) {
                                case "edit":
                                    options.add("refillTime");
                                    options.add("refill%");
                                    options.add("lootTable");
                                    break;
                                case "delete":
                                    options.addAll(LootTableUtil.getTagsList());
                                    break;
                                default:
                                    break;
                            }
                            break;
                        case "spawning":
                            switch (args[1].toLowerCase()) {
                                case "edit":
                                    options.add("entity");
                                    options.add("respawnTime");
                                    options.add("radius");
                                    options.add("spawnAmount");
                                    options.add("radiusAmount");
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
                        case "loottable":
                            options.addAll(LootTableUtil.getTagsList());
                            break;
                        default:
                            break;
                    }
                    break;
                default:
                    break;
            }
        }

        List<String> completions = StringUtil.copyPartialMatches(args[args.length - 1], options, new ArrayList<>());
        Collections.sort(completions);
        return completions;
    }
}