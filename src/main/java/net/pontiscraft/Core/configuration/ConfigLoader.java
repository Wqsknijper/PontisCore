package net.pontiscraft.Core.configuration;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class ConfigLoader {

    private FileConfiguration config;
    private final JavaPlugin main;
    public ConfigLoader(JavaPlugin main) {
        this.main = main;
    }

    public FileConfiguration loadConfig() {
        this.main.saveDefaultConfig();

        this.config = this.main.getConfig();
        return this.config;
    }

}
