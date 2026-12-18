package net.nopp.ac.check.impl.movement;

import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * Sustained speed check: averages the horizontal movement over a 20-tick
 * window and compares it to the state's theoretical maximum. Catches speed
 * hacks that stay just under the per-tick check.
 */
public final class SpeedB extends Check {

    public SpeedB() {
        super("speed-b", 'B', CheckType.MOVEMENT);
    }

    @Override
    public void handleMove(PlayerData data) {
        PlayerData.MoveData m = data.move();
        if (!m.positionChanged) return;
        if (ex(data, ExemptType.TELEPORT, ExemptType.VELOCITY, ExemptType.WATER, ExemptType.LAVA,
                ExemptType.WEB, ExemptType.CLIMBABLE, ExemptType.SLIME, ExemptType.FLYING,
                ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.RIDING, ExemptType.SWIMMING,
                ExemptType.ELYTRA, ExemptType.PING, ExemptType.SERVER_LAG, ExemptType.JOIN)) {
            m.windowDist = 0;
            m.windowTicks = 0;
            return;
        }
        m.windowDist += m.horizDelta;
        m.windowTicks++;
        if (m.windowTicks >= 20) {
            double avg = m.windowDist / m.windowTicks;
            double expected = (data.action().sprinting || data.player().isSprinting() ? 0.2863D : 0.2158D)
                    + m.velocityLen
                    + NoppTolerance.get();
            if (avg > expected * 1.12D) {
                flag(data, "S " + String.format("%.3f", avg) + "/" + String.format("%.3f", expected));
            }
            m.windowDist = 0;
            m.windowTicks = 0;
        }
    }

    private static final class NoppTolerance {
        static double get() {
            return net.nopp.ac.Nopp.get().config().movementTolerance
                    + net.nopp.ac.Nopp.get().config().pingTolerance * 0.3D;
        }
    }
}
