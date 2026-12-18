package net.nopp.ac.util;

import com.github.retrooper.packetevents.manager.server.ServerVersion;

/**
 * Vanilla movement physics, version-aware.
 *
 * <p>The core constants (jump velocity, gravity, air drag, ground/air friction)
 * are identical from 1.8 through 1.21; 1.20.5+ exposes gravity as an entity
 * attribute but keeps the same default. Centralising them here lets a check
 * never hard-code a version-specific value, and gives the version checkpoints
 * where behaviour genuinely differs (swimming, elytra, climbing).</p>
 *
 * <p>Behind Via the client keeps its own version physics, but the protocol
 * translation preserves world coordinates, and the core constants are stable
 * across every supported client, so the server-side detection uses these
 * constants for every client version.</p>
 */
public final class Physics {

    private Physics() {
    }

    /** Vanilla jump velocity (blocks/tick). Stable 1.8-1.21. */
    public static double jump() {
        return 0.42D;
    }

    /** Vanilla gravity applied to the vertical velocity each tick. */
    public static double gravity() {
        return 0.08D;
    }

    /** Vertical air drag multiplier applied after gravity. */
    public static double airDrag() {
        return 0.98D;
    }

    /** Horizontal friction when on the ground (slipperiness-scaled base). */
    public static double groundFriction() {
        return 0.6D;
    }

    /** Horizontal friction while airborne. */
    public static double airFriction() {
        return 0.91D;
    }

    /** Climbable (ladder/vine) vertical speed. */
    public static double ladderSpeed() {
        return 0.2D;
    }

    /** Base fly speed (creative flight). */
    public static double flySpeed() {
        return 0.05D;
    }

    /** Vertical speed a flying player may add per tick (flySpeed * 3). */
    public static double flyVertical() {
        return flySpeed() * 3.0D;
    }

    /** 1.13+ swim movement differs from the legacy (1.8-1.12) water behaviour. */
    public static boolean newSwim() {
        return Version.atLeast1_13();
    }

    /** 1.9+ adds the elytra, which changes air control entirely. */
    public static boolean hasElytra() {
        return Version.atLeast1_9();
    }

    /** 1.14+ reworked ladder/climb movement. */
    public static boolean newClimb() {
        return Version.isNewerOrEqual(ServerVersion.V_1_14);
    }
}
