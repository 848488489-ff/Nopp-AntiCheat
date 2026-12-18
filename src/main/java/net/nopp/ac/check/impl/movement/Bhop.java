package net.nopp.ac.check.impl.movement;

import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * Bhop check. A legitimate hop loses speed to air friction; a bhop keeps (or
 * gains) speed on every jump. This check counts consecutive hops whose
 * launch speed exceeds the walk limit and flags after a few of them.
 */
public final class Bhop extends Check {

    public Bhop() {
        super("bhop", 'B', CheckType.MOVEMENT);
    }

    @Override
    public void handleMove(PlayerData data) {
        PlayerData.MoveData m = data.move();
        if (!m.positionChanged) return;
        if (ex(data, ExemptType.TELEPORT, ExemptType.VELOCITY, ExemptType.WATER, ExemptType.LAVA,
                ExemptType.WEB, ExemptType.CLIMBABLE, ExemptType.SLIME, ExemptType.FLYING,
                ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.RIDING, ExemptType.SWIMMING,
                ExemptType.ELYTRA, ExemptType.PING, ExemptType.SERVER_LAG, ExemptType.JOIN)) {
            m.bhopCount = 0;
            return;
        }
        boolean air = !m.realGround;
        if (air) {
            // Just left the ground: the launch speed of this hop.
            if (m.simAirTicks <= 3 && m.horizDelta > 0.30D) {
                m.bhopCount++;
                if (m.bhopCount >= 5) {
                    flag(data, "Bhop x" + m.bhopCount + " " + fmt(m.horizDelta));
                    m.bhopCount = 0;
                }
            }
        } else {
            m.bhopCount = 0;
        }
    }

    private static String fmt(double d) {
        return String.format("%.3f", d);
    }
}
