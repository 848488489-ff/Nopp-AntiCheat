package net.nopp.ac.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

/**
 * Loads and reloads the plugin configuration (config.yml). Values are read
 * with defaults so a missing key never breaks a check.
 */
public final class ConfigManager {

    private final JavaPlugin plugin;
    private FileConfiguration config;

    // settings
    public boolean alerts = true;
    public boolean punish = true;
    public boolean setback = true;
    /** Whether new players are scanned by default. False = opt-in only (a player must choose nopp to be scanned). */
    public boolean scanByDefault = false;
    public double minVlToSetback = 5;
    public double minVlToPunish = 25;
    public int alertInterval = 0;
    public List<String> punishCommands = new ArrayList<String>();
    public int maxPunishmentsPerMinute = 1;
    public int decayTicks = 600;
    public int decayTaskTicks = 1;
    // Immediate punishment for the server-crash class checks (invalid
    // coordinates, packet flood). Off by default: the player is still kicked,
    // but the (ban) commands below only run when this is enabled.
    public boolean immediatePunish = false;
    public List<String> immediatePunishCommands = new ArrayList<String>();
    // Packet-flood detection: more packets per second than this, sustained for
    // floodSeconds seconds, is treated as a crash attempt.
    public int floodMaxPackets = 1000;
    public int floodSeconds = 2;

    // exempt
    public double maxPing = 350;
    public double minTps = 15.0;
    public int teleportTicks = 10;
    public int respawnTicks = 20;
    public int joinTicks = 40;
    public int velocityTicks = 8;
    public int slimeTicks = 10;
    public int webTicks = 15;
    public int soulSandTicks = 5;
    public int waterTicks = 15;
    public int lavaTicks = 15;
    public boolean creative = true;
    public boolean flying = true;
    public boolean spectator = true;
    public boolean riding = true;
    public boolean elytra = true;
    public boolean swimming = true;
    public boolean bypassPermission = true;
    public double movementTolerance = 0.05;
    public double pingTolerance = 0.06;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.reloadConfig();
        config = plugin.getConfig();
        alerts = config.getBoolean("settings.alerts", alerts);
        punish = config.getBoolean("settings.punish", punish);
        setback = config.getBoolean("settings.setback", setback);
        scanByDefault = config.getBoolean("settings.scan-by-default", scanByDefault);
        minVlToSetback = config.getDouble("settings.min-vl-to-setback", minVlToSetback);
        minVlToPunish = config.getDouble("settings.min-vl-to-punish", minVlToPunish);
        alertInterval = config.getInt("settings.alert-interval", alertInterval);
        punishCommands = config.getStringList("settings.punish-commands");
        if (punishCommands.isEmpty()) punishCommands.add("kick {player} &c[Nopp] Cheating detected.");
        maxPunishmentsPerMinute = config.getInt("settings.max-punishments-per-minute", maxPunishmentsPerMinute);
        decayTicks = config.getInt("settings.decay-ticks", decayTicks);
        decayTaskTicks = config.getInt("settings.decay-task-ticks", decayTaskTicks);
        immediatePunish = config.getBoolean("settings.immediate-punish", immediatePunish);
        immediatePunishCommands = config.getStringList("settings.immediate-punish-commands");
        if (immediatePunishCommands.isEmpty()) {
            immediatePunishCommands.add("kick {player} &c[Nopp] Server-crash attempt blocked.");
            immediatePunishCommands.add("ban-ip {player} &c[Nopp] Server-crash attempt blocked.");
        }
        floodMaxPackets = config.getInt("settings.flood-max-packets", floodMaxPackets);
        floodSeconds = config.getInt("settings.flood-seconds", floodSeconds);

        maxPing = config.getDouble("exempt.max-ping", maxPing);
        minTps = config.getDouble("exempt.min-tps", minTps);
        teleportTicks = config.getInt("exempt.teleport-ticks", teleportTicks);
        respawnTicks = config.getInt("exempt.respawn-ticks", respawnTicks);
        joinTicks = config.getInt("exempt.join-ticks", joinTicks);
        velocityTicks = config.getInt("exempt.velocity-ticks", velocityTicks);
        slimeTicks = config.getInt("exempt.slime-ticks", slimeTicks);
        webTicks = config.getInt("exempt.web-ticks", webTicks);
        soulSandTicks = config.getInt("exempt.soul-sand-ticks", soulSandTicks);
        waterTicks = config.getInt("exempt.water-ticks", waterTicks);
        lavaTicks = config.getInt("exempt.lava-ticks", lavaTicks);
        creative = config.getBoolean("exempt.creative", creative);
        flying = config.getBoolean("exempt.flying", flying);
        spectator = config.getBoolean("exempt.spectator", spectator);
        riding = config.getBoolean("exempt.riding", riding);
        elytra = config.getBoolean("exempt.elytra", elytra);
        swimming = config.getBoolean("exempt.swimming", swimming);
        bypassPermission = config.getBoolean("exempt.bypass-permission", bypassPermission);
        movementTolerance = config.getDouble("exempt.movement-tolerance", movementTolerance);
        pingTolerance = config.getDouble("exempt.ping-tolerance", pingTolerance);
    }

    public CheckConfig checkConfig(String key) {
        ConfigurationSection sec = config.getConfigurationSection("checks." + key);
        if (sec == null) return CheckConfig.defaults();
        return new CheckConfig(
                sec.getBoolean("enabled", true),
                sec.getDouble("max-vl", 20),
                sec.getDouble("buffer", 5),
                sec.getBoolean("setback", true),
                sec.getBoolean("punish", true),
                sec.getDouble("decay", 4));
    }

    public double pingTolerance() {
        return movementTolerance + pingTolerance * 0.2;
    }
}
