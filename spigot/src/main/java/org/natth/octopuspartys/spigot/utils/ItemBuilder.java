package org.natth.octopuspartys.spigot.utils;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class ItemBuilder {

    public static ItemStack createItem(Material material, int amount, short damage, String name, List<String> lore) {
        ItemStack item = new ItemStack(material, amount, damage);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (name != null)
                meta.setDisplayName(name);
            if (lore != null && !lore.isEmpty())
                meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static Material getMaterial(String v8Name, String newName) {
        try {
            return Material.valueOf(newName);
        } catch (IllegalArgumentException e1) {
            try {
                return Material.valueOf(v8Name);
            } catch (IllegalArgumentException e2) {
                return Material.STONE; // Fallback
            }
        }
    }

    public static ItemStack getPlayerHead() {
        Material mat = getMaterial("SKULL_ITEM", "PLAYER_HEAD");
        short damage = mat.name().equals("SKULL_ITEM") ? (short) 3 : 0;
        return new ItemStack(mat, 1, damage);
    }

    public static Material getVersionedMaterial(String v8Name, String newName) {
        return getMaterial(v8Name, newName);
    }

    public static ItemStack getStainedGlassPane(short color, String modernName) {
        Material mat = getMaterial("STAINED_GLASS_PANE", modernName);
        if (mat.name().equals("STAINED_GLASS_PANE")) {
            return new ItemStack(mat, 1, color);
        } else {
            return new ItemStack(mat, 1);
        }
    }

    public static ItemStack getDye(short color, String modernName) {
        Material mat = getMaterial("INK_SACK", modernName);
        if (mat.name().equals("INK_SACK")) {
            return new ItemStack(mat, 1, color);
        } else {
            return new ItemStack(mat, 1);
        }
    }

    public static ItemStack getTerracotta(short color, String modernName) {
        Material mat = getMaterial("STAINED_CLAY", modernName);
        if (mat.name().equals("STAINED_CLAY") || mat.name().equals("HARD_CLAY")) {
            return new ItemStack(mat, 1, color);
        } else {
            return new ItemStack(mat, 1);
        }
    }
}
