package net.nopp.ac.manager;

import net.nopp.ac.check.Check;
import net.nopp.ac.config.ConfigManager;
import net.nopp.ac.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

/**
 * Formats and broadcasts anticheat alerts to players with nopp.alerts.
 */
public final class AlertManager {

    private final ConfigManager config;

    public AlertManager(ConfigManager config) {
        this.config = config;
    }

    public void alert(PlayerData data, Check check, double vl, String detail) {
        if (!config.alerts) return;
        Player p = data.player();
        String prefix = ChatColor.DARK_GRAY + "[" + ChatColor.RED + "Nopp" + ChatColor.DARK_GRAY + "] ";
        String text = prefix
                + ChatColor.RED + check.name() + ChatColor.GRAY + " (" + check.type() + ") "
                + ChatColor.GOLD + (p != null ? p.getName() : "?")
                + ChatColor.DARK_GRAY + " x" + (int) vl
                + ChatColor.GRAY + " - " + detail;
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.hasPermission("nopp.alerts")) online.sendMessage(text);
        }
        Bukkit.getConsoleSender().sendMessage(text);
    }
}
