package net.nopp.ac.check.impl.movement;

import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * Horizontal speed check (加速). Compares the NET horizontal displacement over
 * a short window against the legal maximum for that window (ticks * max speed
 * per tick). A net displacement is robust against packet reordering: a high
 * latency jitter cancels out (the player does not actually leave the window),
 * while a sustained cheat direction accumulates and is caught. This replaces a
 * per-packet delta comparison, which mis-flags when reordered packets produce
 * a huge single-packet delta.
 */
public final class SpeedA extends Check {

    private static final int WINDOW = 20;

    public SpeedA() {
        super("speed-a", 'A', CheckType.MOVEMENT);
    }

    @Override
    public void handleMove(PlayerData data) {
        PlayerData.MoveData m = data.move();
        if (!m.positionChanged) return;
        if (ex(data, ExemptType.TELEPORT, ExemptType.VELOCITY, ExemptType.WATER, ExemptType.LAVA,
                ExemptType.WEB, ExemptType.CLIMBABLE, ExemptType.SLIME, ExemptType.FLYING,
                ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.RIDING, ExemptType.SWIMMING,
                ExemptType.ELYTRA, ExemptType.PING, ExemptType.SERVER_LAG, ExemptType.JOIN)) {
            m.winTicks = 0;
            return;
        }

        // Start a fresh window.
        if (m.winTicks <= 0) {
            m.winX = m.x;
            m.winZ = m.z;
            m.winTicks = 1;
            return;
        }
        m.winTicks++;

        double netDist = Math.hypot(m.x - m.winX, m.z - m.winZ);
        // Legal window displacement = ticks * legal speed per tick + slack.
        double maxDist = m.winTicks * m.predictedHoriz + 0.35D;
        if (netDist > maxDist) {
            flag(data, "H " + fmt(netDist) + "/" + fmt(maxDist) + " w" + m.winTicks);
            m.winX = m.x;
            m.winZ = m.z;
            m.winTicks = 1;
            return;
        }
        // Roll the window so the start point never goes stale.
        if (m.winTicks >= WINDOW) {
            m.winX = m.x;
            m.winZ = m.z;
            m.winTicks = 1;
        }
    }

    private static String fmt(double d) {
        return String.format("%.3f", d);
    }
}
