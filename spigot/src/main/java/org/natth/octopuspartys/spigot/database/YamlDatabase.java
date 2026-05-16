package org.natth.octopuspartys.spigot.database;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.natth.octopuspartys.spigot.OctopusPartysSpigot;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class YamlDatabase implements IDatabase {

    private final OctopusPartysSpigot plugin;
    private File file;
    private FileConfiguration config;

    public YamlDatabase(OctopusPartysSpigot plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean connect() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdir();
        }

        file = new File(plugin.getDataFolder(), "friends.yml");
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create friends.yml!");
                return false;
            }
        }

        config = YamlConfiguration.loadConfiguration(file);
        return true;
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save friends.yml!");
        }
    }

    @Override
    public List<UUID> getFriends(UUID player) {
        List<UUID> friends = new ArrayList<>();
        List<String> list = config.getStringList(player.toString());
        for (String s : list) {
            try {
                friends.add(UUID.fromString(s));
            } catch (Exception ignored) {
            }
        }
        return friends;
    }

    @Override
    public void addFriend(UUID player, UUID friend) {
        List<String> list = config.getStringList(player.toString());
        if (!list.contains(friend.toString())) {
            list.add(friend.toString());
            config.set(player.toString(), list);
            save();
        }
    }

    @Override
    public void removeFriend(UUID player, UUID friend) {
        List<String> list = config.getStringList(player.toString());
        if (list.contains(friend.toString())) {
            list.remove(friend.toString());
            config.set(player.toString(), list);
            save();
        }
    }
}
