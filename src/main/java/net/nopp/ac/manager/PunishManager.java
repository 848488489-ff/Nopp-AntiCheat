package net.nopp.ac.manager;

import net.nopp.ac.Nopp;
import net.nopp.ac.check.Check;
import net.nopp.ac.config.ConfigManager;
import net.nopp.ac.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Runs the configured punishment commands, throttled per player per minute.
 */
public final class PunishManager {

    private final ConfigManager config;
    private final Map<UUID, Long> lastPunish = new HashMap<UUID, Long>();

    public PunishManager(ConfigManager config) {
        this.config = config;
    }

    public void punish(PlayerData data, Check check) {
        if (!config.punish) return;
        Player p = data.player();
        if (p == null) return;
        long now = System.currentTimeMillis();
        Long last = lastPunish.get(data.uuid());
        if (last != null && now - last < 60_000L / Math.max(1, config.maxPunishmentsPerMinute)) {
            return;
        }
        lastPunish.put(data.uuid(), now);
        Location loc = p.getLocation();
        String base = String.valueOf((int) check.vl());
        for (String raw : config.punishCommands) {
            String cmd = raw
                    .replace("{player}", p.getName())
                    .replace("{world}", loc.getWorld() != null ? loc.getWorld().getName() : "world")
                    .replace("{x}", String.valueOf(loc.getBlockX()))
                    .replace("{y}", String.valueOf(loc.getBlockY()))
                    .replace("{z}", String.valueOf(loc.getBlockZ()))
                    .replace("{check}", check.key())
                    .replace("{vl}", base);
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
        }
    }

    /**
     * Immediate punishment for server-crash attempts (invalid coordinates,
     * packet flood). The player is always kicked right away; when the
     * immediate-punish switch is on the configured commands (usually an IP
     * ban) are run as well. This is not throttled: a crash attempt must be
     * cut off the moment it is detected.
     */
    public void punishImmediate(PlayerData data, Check check) {
        final Player p = data.player();
        if (p == null) return;
        final String name = p.getName();
        final String key = check.key();
        final int vl = (int) check.vl();
        final boolean ban = config.immediatePunish;
        final List<String> cmds = config.immediatePunishCommands;
        // Bukkit API (kick / dispatch commands) must run on the main thread,
        // but the checks fire from the packet (Netty) thread.
        Bukkit.getScheduler().runTask(Nopp.get().plugin(), new Runnable() {
            @Override
            public void run() {
                Player target = Bukkit.getPlayerExact(name);
                if (target == null) return;
                if (ban) {
                    for (String raw : cmds) {
                        String cmd = raw
                                .replace("{player}", name)
                                .replace("{check}", key)
                                .replace("{vl}", String.valueOf(vl));
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
                    }
                } else {
                    target.kickPlayer("§c[Nopp] " + key + " - server-crash attempt blocked.");
                }
            }
        });
    }
}
