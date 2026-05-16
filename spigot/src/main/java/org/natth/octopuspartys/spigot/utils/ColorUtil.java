package org.natth.octopuspartys.spigot.utils;

import org.bukkit.ChatColor;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ColorUtil {
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private static boolean supportsHex = true;

    public static String format(String message) {
        if (message == null)
            return null;
        if (supportsHex) {
            try {
                Matcher matcher = HEX_PATTERN.matcher(message);
                StringBuffer buffer = new StringBuffer();
                while (matcher.find()) {
                    String hex = matcher.group(1);
                    Object color = net.md_5.bungee.api.ChatColor.class.getMethod("of", String.class).invoke(null,
                            "#" + hex);
                    matcher.appendReplacement(buffer, color.toString());
                }
                message = matcher.appendTail(buffer).toString();
            } catch (Exception | Error e) {
                supportsHex = false;
            }
        }
        return ChatColor.translateAlternateColorCodes('&', message);
    }
}
