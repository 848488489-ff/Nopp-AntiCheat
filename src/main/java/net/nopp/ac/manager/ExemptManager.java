package net.nopp.ac.manager;

import net.nopp.ac.config.ConfigManager;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.util.Mat;
import net.nopp.ac.util.ServerLag;
import net.nopp.ac.util.Version;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

/**
 * Decides whether a check may flag for a player. All exemption rules live
 * here so the checks stay small and the tuning stays in one place.
 */
public final class ExemptManager {

    private final ConfigManager config;

    public ExemptManager(ConfigManager config) {
        this.config = config;
    }

    public boolean isExempt(PlayerData data, ExemptType... types) {
        for (ExemptType t : types) {
            if (exempt(data, t)) {
                return true;
            }
        }
        return false;
    }

    /** Like isExempt, but returns the first matching exemption reason (for diagnostics). */
    public ExemptType firstExempt(PlayerData data, ExemptType... types) {        for (ExemptType t : types) {
            if (exempt(data, t)) {
                return t;
            }
        }
        return null;
    }

    private boolean exempt(PlayerData data, ExemptType type) {
        Player p = data.player();
        if (p == null) return true;
        PlayerData.MoveData m = data.move();
        switch (type) {
            case BYPASS:
                return config.bypassPermission && p.hasPermission("nopp.bypass");
            case SERVER_LAG:
                // TPS exemptions are disabled: a lag spike must never pause
                // the checks, that would be a free bypass.
                return false;
            case PING:
                // Ping exemptions are disabled: the keep-alive RTT estimate is
                // unreliable behind Via / proxies (it read ~2000 ms here) and
                // a high ping would disable every timing-sensitive check.
                return false;
            case JOIN:
                return data.ticks() < config.joinTicks;
            case TELEPORT:
                // Only a real teleport / setback (teleporting flag) exempts.
                // The teleportTicks counter alone is a latency correction and
                // must not keep the checks off for high-ping clients.
                return m.teleporting;
            case RESPAWN:
                return m.teleportTicks > 0;
            case VELOCITY:
                // Exempt only while the observed move matches the velocity the
                // server actually applied (knockback). A knockback boost adds
                // its own speed on top (e.g. a hurt boost with withStrafe 3.5):
                // the move then far exceeds velocityLen and must NOT be exempt.
                return m.velocityTicks > 0
                        && m.horizDelta <= m.velocityLen + 0.35D
                        && Math.abs(m.vertDelta) <= Math.abs(m.kbY) + 0.45D;
            case WATER:
                return envExempt(data, m.waterTicks);
            case LAVA:
                return envExempt(data, m.lavaTicks);
            case WEB:
                return envExempt(data, m.webTicks);
            case CLIMBABLE:
                return envExempt(data, m.climbTicks);
            case SLIME:
                return envExempt(data, m.slimeTicks);
            case SOUL_SAND:
                return envExempt(data, m.soulTicks);
            case ICE:
                return envExempt(data, m.iceTicks);
            case SNOW:
                return m.iceTicks > 0;
            case RIDING:
                return p.isInsideVehicle();
            case FLYING:
                return config.flying && p.getAllowFlight() && p.isFlying();
            case CREATIVE:
                return config.creative && p.getGameMode() == GameMode.CREATIVE;
            case SPECTATOR:
                return config.spectator && p.getGameMode() == GameMode.SPECTATOR;
            case ELYTRA:
                return config.elytra && isGliding(p);
            case SWIMMING:
                return config.swimming && (isSwimming(p) || m.waterTicks > 0);
            case USING_ITEM:
                return data.action().usingItem;
            case INVENTORY:
                return data.action().inventoryOpen;
            case BLOCKING:
                return isBlocking(p);
            default:
                return false;
        }
    }

    /**
     * Environment exemptions (water / lava / web / vines / slime / ice /
     * soul sand) are meant for slow movement inside those blocks. A fast air
     * move (a fly or speed hack) must not be exempt just because the
     * client-declared position happens to be near water or vines: if the
     * player is genuinely airborne (robust ground flag) for a while and moves
     * quickly (upward or horizontal), the exemption is dropped.
     */
    private static boolean envExempt(PlayerData data, int ticks) {
        if (ticks <= 0) return false;
        PlayerData.MoveData m = data.move();
        boolean fastAir = !m.realGround && m.airTicks > 6
                && (Math.abs(m.vertDelta) > 0.25D || m.horizDelta > 0.6D);
        return !fastAir;
    }

    private static boolean isGliding(Player p) {
        // Player#isGliding was added in 1.9; it does not exist on the 1.8 compile classpath.
        return Version.atLeast1_9() && reflectBoolean(p, "isGliding");
    }

    private static boolean isSwimming(Player p) {
        // Player#isSwimming was added in 1.13; it does not exist on the 1.8 compile classpath.
        return Version.atLeast1_13() && reflectBoolean(p, "isSwimming");
    }

    /** Invoke a boolean getter by name via reflection (works on newer server versions). */
    private static boolean reflectBoolean(Player p, String method) {
        try {
            return Boolean.TRUE.equals(Player.class.getMethod(method).invoke(p));
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean isBlocking(Player p) {
        try {
            return p.isBlocking();
        } catch (Throwable t) {
            return false;
        }
    }

    /** True when the player is standing on or inside a non-exempt solid block (for ground checks). */
    public static boolean solidBelow(Player p) {
        Block b = p.getLocation().getBlock().getRelative(0, -1, 0);
        Material m = b.getType();
        return m != null && m.isSolid() && !Mat.isLiquid(m);
    }
}
