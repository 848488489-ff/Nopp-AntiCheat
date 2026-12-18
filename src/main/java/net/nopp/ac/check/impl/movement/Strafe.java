package net.nopp.ac.check.impl.movement;

import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * Strafe check. In the air, a player can move at most ~0.33 blocks/tick (a
 * sprint jump). Sustained air speed above that, with no vertical assist, is
 * the strafe/speed hack.
 */
public final class Strafe extends Check {

    public Strafe() {
        super("strafe", 'F', CheckType.MOVEMENT);
    }

    @Override
    public void handleMove(PlayerData data) {
        PlayerData.MoveData m = data.move();
        if (!m.positionChanged) return;
        if (m.onGround) return;
        if (ex(data, ExemptType.TELEPORT, ExemptType.VELOCITY, ExemptType.WATER, ExemptType.LAVA,
                ExemptType.WEB, ExemptType.CLIMBABLE, ExemptType.SLIME, ExemptType.FLYING,
                ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.RIDING, ExemptType.SWIMMING,
                ExemptType.ELYTRA, ExemptType.PING, ExemptType.SERVER_LAG)) {
            return;
        }
        if (m.simAirTicks < 4 || m.simAirTicks > 30) return;
        m.windowDist += m.horizDelta;
        m.windowTicks++;
        if (m.windowTicks >= 10) {
            double avg = m.windowDist / m.windowTicks;
            if (avg > 0.33D + 0.05D) {
                flag(data, "A " + String.format("%.3f", avg));
            }
            m.windowDist = 0;
            m.windowTicks = 0;
        }
    }
}
