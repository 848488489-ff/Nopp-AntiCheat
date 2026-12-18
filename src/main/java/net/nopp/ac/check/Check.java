package net.nopp.ac.check;

import com.github.retrooper.packetevents.event.PacketEvent;
import net.nopp.ac.Nopp;
import net.nopp.ac.config.CheckConfig;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;
import org.bukkit.event.Event;

/**
 * Base class for every check. A check observes packets and/or Bukkit events
 * for one player and calls flag() when it detects cheating.
 */
public abstract class Check {

    private final String key;
    private final char type;
    private final CheckType category;
    private final CheckConfig cfg;
    private double vl;
    private double buffer;
    /** Cumulative violation count (never decays) - what /nopp checks reports. */
    private long totalFlags;

    protected Check(String key, char type, CheckType category) {
        this.key = key;
        this.type = type;
        this.category = category;
        this.cfg = Nopp.get().config().checkConfig(key);
    }

    public String key() {
        return key;
    }

    public String name() {
        return key;
    }

    public char type() {
        return type;
    }

    public CheckType category() {
        return category;
    }

    public double maxVl() {
        return cfg.maxVl;
    }

    public double decayPerSecond() {
        return cfg.decay;
    }

    public double vl() {
        return vl;
    }

    public long totalFlags() {
        return totalFlags;
    }

    public boolean setbackEnabled() {
        return cfg.setback;
    }

    public boolean punishEnabled() {
        return cfg.punish;
    }

    /** Called for every PacketEvents packet of this player. */
    public void handlePacket(PlayerData data, PacketEvent event) {
    }

    /** Called after the movement processor updated the deltas for a movement packet. */
    public void handleMove(PlayerData data) {
    }

    /** Called for Bukkit events (join/quit/teleport/etc.). */
    public void handleBukkit(PlayerData data, Event event) {
    }

    /** Called once per server tick for clean-violation decay. */
    public void handleTick(PlayerData data) {
    }

    /** Record a violation. Adds to the buffer first; a filled buffer raises vl. */
    public void flag(PlayerData data, String detail) {
        if (!data.online()) return;
        buffer += 1.0D;
        if (buffer <= cfg.buffer) return;
        buffer = 0.0D;
        vl += 1.0D;
        totalFlags++;
        data.move().flagged = true;
        data.move().lastFlagTick = data.ticks();
        Nopp n = Nopp.get();
        int interval = n.config().alertInterval;
        if (interval <= 0 || ((int) vl) % (interval + 1) == 0) {
            n.alert().alert(data, this, vl, detail);
        }
        if (n.config().setback && cfg.setback && vl >= n.config().minVlToSetback) {
            n.movement().setback(data, this);
        }
        if (cfg.punish && vl >= cfg.maxVl) {
            n.punish().punish(data, this);
        }
    }

    /** Decay the violation level while the player is clean. */
    public void decay(double amount) {
        if (amount <= 0) return;
        vl = Math.max(0.0D, vl - amount);
        if (vl == 0) buffer = 0.0D;
    }

    /** Whether this check is enabled in the configuration. */
    public boolean isEnabled() {
        return cfg.enabled;
    }

    /**
     * Record a violation that must be punished immediately. Used by the
     * server-crash class checks (impossible coordinates, packet flood): the
     * player is kicked right away, and when the immediate-punish config
     * switch is on the configured commands (usually an IP ban) are also run.
     * This bypasses the normal buffer / vl accumulation on purpose.
     */
    public void flagImmediate(PlayerData data, String detail) {
        if (!data.online()) return;
        if (!cfg.enabled) return;
        vl += 1.0D;
        totalFlags++;
        data.move().flagged = true;
        data.move().lastFlagTick = data.ticks();
        Nopp n = Nopp.get();
        int interval = n.config().alertInterval;
        if (interval <= 0 || ((int) vl) % (interval + 1) == 0) {
            n.alert().alert(data, this, vl, detail);
        }
        n.punish().punishImmediate(data, this);
    }

    public void reset() {
        vl = 0.0D;
        buffer = 0.0D;
    }

    /** True when any of the given exemption reasons applies to the player. */
    protected final boolean ex(PlayerData data, ExemptType... types) {
        return Nopp.get().exempt().isExempt(data, types);
    }
}
