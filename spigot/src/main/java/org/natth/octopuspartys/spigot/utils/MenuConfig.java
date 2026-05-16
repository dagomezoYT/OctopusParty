package org.natth.octopuspartys.spigot.utils;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.natth.octopuspartys.spigot.OctopusPartysSpigot;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.ArrayList;

public class MenuConfig {

    private final OctopusPartysSpigot plugin;
    private FileConfiguration cfg;

    public MenuConfig(OctopusPartysSpigot plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "menus.yml");
        if (!file.exists()) {
            plugin.saveResource("menus.yml", false);
        }
        cfg = YamlConfiguration.loadConfiguration(file);

        // Merge defaults from jar
        InputStream def = plugin.getResource("menus.yml");
        if (def != null) {
            YamlConfiguration defaults = YamlConfiguration.loadConfiguration(
                    new InputStreamReader(def, StandardCharsets.UTF_8));
            cfg.setDefaults(defaults);
        }
    }

    /** Get a color-formatted string value */
    public String get(String path, String fallback) {
        String value = cfg.getString(path, fallback);
        return ColorUtil.format(value != null ? value : fallback);
    }

    /** Get a color-formatted string list */
    public List<String> getList(String path, List<String> fallback) {
        if (!cfg.isList(path))
            return fallback;
        List<String> raw = cfg.getStringList(path);
        List<String> result = new ArrayList<>();
        for (String s : raw)
            result.add(ColorUtil.format(s));
        return result;
    }
}
