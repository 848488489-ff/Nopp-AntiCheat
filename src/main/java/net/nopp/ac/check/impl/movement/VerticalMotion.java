package net.nopp.ac.check.impl.movement;

import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * Vertical-motion check. A legitimate jump decays quickly; a fly that climbs
 * or holds height produces a long upward run or a big accumulated rise. This
 * check flags sustained upward motion that vanilla physics cannot produce.
 */
public final class VerticalMotion extends Check {

    public VerticalMotion() {
        super("verticalmotion", 'V', CheckType.MOVEMENT);
    }

    @Override
    public void handleMove(PlayerData data) {
        PlayerData.MoveData m = data.move();
        if (!m.positionChanged) return;
        if (ex(data, ExemptType.TELEPORT, ExemptType.VELOCITY, ExemptType.WATER, ExemptType.LAVA,
                ExemptType.WEB, ExemptType.CLIMBABLE, ExemptType.SLIME, ExemptType.FLYING,
                ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.RIDING, ExemptType.SWIMMING,
                ExemptType.ELYTRA, ExemptType.PING, ExemptType.SERVER_LAG, ExemptType.JOIN)) {
            m.riseTicks = 0;
            m.riseHeight = 0;
            return;
        }
        boolean air = !m.realGround;
        if (!air) {
            m.riseTicks = 0;
            m.riseHeight = 0;
            return;
        }
        if (m.simAirTicks <= 2) return; // the launch ticks of a normal jump
        // A sustained upward run is impossible: a jump decays to a fall within
        // ~6 ticks. Lower thresholds catch a slow steady climb (a "smooth fly"
        // that only gains ~0.02-0.08 per tick). A reordered high-ping packet can
        // produce a single huge delta (a fall, not a rise): cap the per-tick
        // rise so one jittered packet is never read as a climb, and keep the
        // accumulated-height threshold above the ~1.3 a jump can ever reach.
        if (m.vertDelta > 0.02D && m.vertDelta <= 1.0D) {
            m.riseTicks++;
            m.riseHeight += m.vertDelta;
            if (m.riseTicks >= 6 || m.riseHeight > 1.6D) {
                flag(data, "VM t=" + m.riseTicks + " h=" + fmt(m.riseHeight));
                m.riseTicks = 0;
                m.riseHeight = 0;
            }
        } else {
            m.riseTicks = 0;
            m.riseHeight = 0;
        }
    }

    private static String fmt(double d) {
        return String.format("%.3f", d);
    }
}
