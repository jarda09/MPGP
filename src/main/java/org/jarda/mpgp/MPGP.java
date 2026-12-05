package org.jarda.mpgp;

import java.util.logging.Logger;

import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;
import org.jarda.mpgp.command.AdminCommandManager;
import org.jarda.mpgp.config.ConfigManager;
import org.jarda.mpgp.event.AutoRefill;

public class MPGP extends JavaPlugin {
  private ConfigManager configManager;

  private static final int REQUIRED_CONFIG_VERSION = 2;

  public void onEnable() {
    int pluginId = 35819;
    new Metrics(this, pluginId);

    this.saveDefaultConfig();

    if (!checkConfigVersion()) {
      getServer().getPluginManager().disablePlugin(this);
      return;
    }

    this.configManager = new ConfigManager(this);
    this.getCommand("mpgp").setExecutor(new AdminCommandManager());
    this.getCommand("mpgp").setTabCompleter(new AdminCommandManager());
    getServer().getPluginManager().registerEvents(new org.jarda.mpgp.event.SpawningLootListener(), this);
    AutoRefill.timing(true);
  }

  private boolean checkConfigVersion() {
    int version = getConfig().getInt("ConfigVersion", 0);
    if (version == REQUIRED_CONFIG_VERSION) {
      return true;
    }

    Logger log = getLogger();
    log.severe("=========================================");
    log.severe(" Incompatible config.yml");
    log.severe("");
    if (version == 0) {
      log.severe(" The 'ConfigVersion' key is missing from config.yml.");
      log.severe(" You are most likely using a config from an older version.");
    } else {
      log.severe(" Found version: " + version + ", expected: " + REQUIRED_CONFIG_VERSION);
    }
    log.severe("");
    log.severe(" Back up your current config.yml and delete it -");
    log.severe(" a fresh one will be generated on the next startup.");
    log.severe(" The plugin will not enable.");
    log.severe("=========================================");
    return false;
  }

  public ConfigManager getConfigManager() {
    return configManager;
  }

  @Override
  public void onDisable() {
    AutoRefill.stopTasks();
  }
}