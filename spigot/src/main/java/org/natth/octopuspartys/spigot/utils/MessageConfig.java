package org.natth.octopuspartys.spigot.utils;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.natth.octopuspartys.spigot.OctopusPartysSpigot;

import java.io.File;

public class MessageConfig {
    private final OctopusPartysSpigot plugin;
    private FileConfiguration config;
    private File configFile;

    public MessageConfig(OctopusPartysSpigot plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    public void loadConfig() {
        configFile = new File(plugin.getDataFolder(), "messages.yml");
        if (!configFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        config = YamlConfiguration.loadConfiguration(configFile);

        boolean changed = false;
        changed |= addDefault("gui.friends-title", "&8Amigos - Página %page%");
        changed |= addDefault("gui.head-status-online", "&aConectado");
        changed |= addDefault("gui.head-status-offline", "&cDesconectado");
        changed |= addDefault("gui.head-name-format", "&e%s");
        changed |= addDefault("gui.head-click-lore", "&7Click para enviar party");
        changed |= addDefault("gui.empty-slot", "&7Vacío...");
        changed |= addDefault("gui.prev-page", "&aPágina Anterior");
        changed |= addDefault("gui.next-page", "&aSiguiente Página");
        changed |= addDefault("gui.book-name", "&aOpciones / Volver");
        changed |= addDefault("gui.book-lore", java.util.Arrays.asList("&7Click para volver", "&7al menú principal."));
        changed |= addDefault("gui.book-command", "profile");

        if (changed) {
            try {
                config.save(configFile);
            } catch (java.io.IOException e) {
                plugin.getLogger().severe("Could not save updated messages.yml!");
            }
        }
    }

    private boolean addDefault(String path, Object value) {
        if (!config.contains(path)) {
            config.set(path, value);
            return true;
        }
        return false;
    }

    public String getMsg(String path) {
        if (config.contains(path)) {
            return ColorUtil.format(config.getString(path));
        }
        return ColorUtil.format("&cMessage '" + path + "' not found.");
    }

    public String getMsg(String path, String targetPlayer) {
        return getMsg(path).replace("%player%", targetPlayer);
    }

    public java.util.List<String> getMsgList(String path) {
        if (config.contains(path)) {
            java.util.List<String> list = new java.util.ArrayList<>();
            for (String str : config.getStringList(path)) {
                list.add(ColorUtil.format(str));
            }
            return list;
        }
        return java.util.Collections.singletonList(ColorUtil.format("&cMessage list '" + path + "' not found."));
    }
}
