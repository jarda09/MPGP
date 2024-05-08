package org.jarda.mpgp;

import org.bukkit.plugin.java.JavaPlugin;
import org.jarda.mpgp.command.AdminCommandManager;
import org.jarda.mpgp.config.ConfigManager;
import org.jarda.mpgp.event.AutoRefill;

public class MPGP extends JavaPlugin {
  private ConfigManager configManager;

  public void onEnable(){
    this.saveDefaultConfig();
    this.configManager = new ConfigManager(this);
    this.getCommand("mpgp").setExecutor(new AdminCommandManager());
    this.getCommand("mpgp").setTabCompleter(new AdminCommandManager());
    AutoRefill.timing();
  }
  public ConfigManager getConfigManager() {
    return configManager;
  }
}