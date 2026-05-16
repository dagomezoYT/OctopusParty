package org.natth.octopuspartys.spigot.menus;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.natth.octopuspartys.spigot.OctopusPartysSpigot;
import org.natth.octopuspartys.spigot.utils.ItemBuilder;
import org.natth.octopuspartys.spigot.utils.MenuConfig;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class FriendsMenu implements Listener {

    private final OctopusPartysSpigot plugin;
    private final java.util.Map<UUID, Integer> playerPages = new java.util.concurrent.ConcurrentHashMap<>();

    public FriendsMenu(OctopusPartysSpigot plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public void open(Player player) {
        open(player, 0);
    }

    public void open(Player player, int page) {
        playerPages.put(player.getUniqueId(), page);
        MenuConfig m = plugin.getMenus();

        String title = m.get("friends-menu.title", "&8Friends");
        Inventory inv = Bukkit.createInventory(null, 54, title);

        int[] innerSlots = {
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41, 42, 43
        };

        // ─── LIBRO slot 49 ────────────────────────────────────────────
        String bookName = m.get("friends-menu.book-name", "&aOptions / Back");
        List<String> bookLore = m.getList("friends-menu.book-lore",
                Arrays.asList("&7Click to go back", "&7to the profile menu."));
        inv.setItem(49, ItemBuilder.createItem(Material.BOOK, 1, (short) 0, bookName, bookLore));

        // ─── SLOTS INTERNOS DE AMIGOS (28 slots) ─────────────────────

        List<UUID> friends = plugin.getFriendsManager().getFriends(player.getUniqueId());
        int startIndex = page * innerSlots.length;
        int endIndex = Math.min(startIndex + innerSlots.length, friends.size());

        Material skullMat = ItemBuilder.getVersionedMaterial("SKULL_ITEM", "PLAYER_HEAD");

        // Tinte GRIS para slots vacíos
        ItemStack emptySlot = ItemBuilder.createItem(
                ItemBuilder.getVersionedMaterial("INK_SACK", "GRAY_DYE"),
                1, (short) 8,
                m.get("friends-menu.empty-slot-name", "&7Empty slot"), null);

        for (int i = 0; i < innerSlots.length; i++) {
            int friendIndex = startIndex + i;
            if (friendIndex < friends.size()) {
                UUID uid = friends.get(friendIndex);
                org.bukkit.OfflinePlayer fp = Bukkit.getOfflinePlayer(uid);
                String name = fp.getName() != null ? fp.getName() : "Unknown";
                boolean online = fp.isOnline();

                String status = online
                        ? m.get("friends-menu.head-online", "&aOnline")
                        : m.get("friends-menu.head-offline", "&cOffline");
                String headName = m.get("friends-menu.head-name", "&e%player%")
                        .replace("%player%", name);

                List<String> rawLore = m.getList("friends-menu.head-lore",
                        Arrays.asList(" ", "&7Status: %status%", " ", "&7Click to invite to party"));
                List<String> headLore = new java.util.ArrayList<>();
                
                String partyReqs = m.get("friends-menu.party-status-enabled", "&aActivadas");
                try {
                    org.bukkit.plugin.Plugin lobby = Bukkit.getPluginManager().getPlugin("OctopusLobby");
                    if (lobby != null && lobby.isEnabled()) {
                        Object preferencesManager = lobby.getClass().getMethod("getPreferencesManager").invoke(lobby);
                        Object prefs = preferencesManager.getClass().getMethod("getPreferences", UUID.class).invoke(preferencesManager, uid);
                        if (prefs != null) {
                            String solicitudesParty = (String) prefs.getClass().getMethod("getSolicitudesParty").invoke(prefs);
                            if ("NADIE".equals(solicitudesParty)) {
                                partyReqs = m.get("friends-menu.party-status-disabled", "&cDesactivadas");
                            }
                        }
                    }
                } catch (Exception ignored) {}

                for (String l : rawLore) {
                    headLore.add(l.replace("%status%", status).replace("%party_requests%", partyReqs));
                }

                ItemStack head = ItemBuilder.createItem(skullMat, 1, (short) 3, headName, headLore);
                org.bukkit.inventory.meta.SkullMeta meta = (org.bukkit.inventory.meta.SkullMeta) head.getItemMeta();
                if (meta != null) {
                    meta.setOwner(name);
                    head.setItemMeta(meta);
                }
                inv.setItem(innerSlots[i], head);
            } else {
                inv.setItem(innerSlots[i], emptySlot);
            }
        }

        // ─── PAGINACIÓN CONDICIONAL ───────────────────────────────────
        // Slot 46 = Previous (only if page > 0)
        if (page > 0) {
            inv.setItem(46, ItemBuilder.createItem(
                    ItemBuilder.getVersionedMaterial("SUGAR_CANE", "SUGAR_CANE"), 1, (short) 0,
                    m.get("friends-menu.prev-page-name", "&aPrevious page"), null));
        }
        // Slot 52 = Next (only if more friends exist)
        if (endIndex < friends.size()) {
            inv.setItem(52, ItemBuilder.createItem(
                    ItemBuilder.getVersionedMaterial("SUGAR_CANE", "SUGAR_CANE"), 1, (short) 0,
                    m.get("friends-menu.next-page-name", "&aNext page"), null));
        }

        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        MenuConfig m = plugin.getMenus();
        String title = m.get("friends-menu.title", "&8Friends");

        if (!e.getView().getTitle().equals(title))
            return;
        e.setCancelled(true);
        if (e.getCurrentItem() == null || e.getCurrentItem().getType() == Material.AIR)
            return;

        Player p = (Player) e.getWhoClicked();
        int slot = e.getRawSlot();
        int page = playerPages.getOrDefault(p.getUniqueId(), 0);

        if (slot == 46 && e.getCurrentItem().getType().name().contains("SUGAR_CANE")) {
            if (page > 0)
                open(p, page - 1);

        } else if (slot == 52 && e.getCurrentItem().getType().name().contains("SUGAR_CANE")) {
            List<UUID> friends = plugin.getFriendsManager().getFriends(p.getUniqueId());
            int maxPage = (friends.isEmpty() ? 0 : friends.size() - 1) / 28;
            if (page < maxPage)
                open(p, page + 1);

        } else if (slot == 49) {
            String cmd = m.get("friends-menu.book-command", "profile");
            p.closeInventory();
            p.performCommand(cmd);

        } else if (e.getCurrentItem().getType().name().contains("SKULL")
                || e.getCurrentItem().getType().name().contains("HEAD")) {
            if (e.getCurrentItem().getItemMeta() != null) {
                String rawName = e.getCurrentItem().getItemMeta().getDisplayName();
                String friendName = org.bukkit.ChatColor.stripColor(rawName);
                p.closeInventory();
                p.performCommand("party invite " + friendName);
            }
        }
    }
}
