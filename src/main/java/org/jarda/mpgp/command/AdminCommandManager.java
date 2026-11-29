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
                    case "help":
                        if (args.length == 1) {
                            MessageManager.help(sender);
                            return true;
                        }
                        switch (args[1].toLowerCase()) {
                            case "region":
                                MessageManager.helpRegion(sender);
                                break;
                            case "spawning":
                                MessageManager.helpSpawning(sender);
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
        List<String> options = new ArrayList<>();
        if (!(sender.hasPermission("mpgp.admin")))
            return options;
        if (command.getName().equalsIgnoreCase("mpgp")) {
            switch (args.length) {
                case 1:
                    options.addAll(List.of("pos1", "pos2", "list", "reload", "region", "spawning", "help"));
                    break;
                case 2:
                    switch (args[0].toLowerCase()) {
                        case "region":
                            options.addAll(List.of("create", "edit", "delete", "refill"));
                            break;
                        case "list":
                            options.addAll(LootTableUtil.getLootTableNames());
                            break;
                        case "spawning":
                            options.addAll(List.of("create", "edit", "delete", "spawn"));
                            break;
                        case "help":
                            options.addAll(List.of("region", "spawning"));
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
                                    options.addAll(DataConfig.getMpgpDATAListUtil().getRegionNames());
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
                                    options.addAll(DataConfig.getMpgpDATAListUtil().getSpawningNames());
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
                                    options.addAll(List.of("refillTime", "refill%", "lootTable"));
                                    break;
                                default:
                                    break;
                            }
                            break;
                        case "spawning":
                            switch (args[1].toLowerCase()) {
                                case "edit":
                                    options.addAll(
                                            List.of("entity", "respawnTime", "radius", "spawnAmount", "radiusAmount"));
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