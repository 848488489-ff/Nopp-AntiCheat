package net.nopp.ac.check.impl.movement;

import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * Air-speed check. While the player is genuinely airborne (a real floor
 * below is missing) for a sustained window, the average horizontal speed
 * must stay under the air friction limit. Catches Bhop and velocity-keeping
 * fly modes (LiquidBounce hypixel / vulcan / spartan style) that hold speed
 * in the air.
 */
public final class AirSpeed extends Check {

    public AirSpeed() {
        super("airspeed", 'A', CheckType.MOVEMENT);
    }

    @Override
    public void handleMove(PlayerData data) {
        PlayerData.MoveData m = data.move();
        if (!m.positionChanged) return;
        if (ex(data, ExemptType.TELEPORT, ExemptType.VELOCITY, ExemptType.WATER, ExemptType.LAVA,
                ExemptType.WEB, ExemptType.CLIMBABLE, ExemptType.SLIME, ExemptType.FLYING,
                ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.RIDING, ExemptType.SWIMMING,
                ExemptType.ELYTRA, ExemptType.PING, ExemptType.SERVER_LAG, ExemptType.JOIN)) {
            m.airSpeedTicks = 0;
            m.airSpeedDist = 0;
            return;
        }
        // Real air: onGround spoofed or no floor below. Skip the launch ramp.
        boolean air = !m.realGround;
        if (!air || m.simAirTicks < 10) {
            m.airSpeedTicks = 0;
            m.airSpeedDist = 0;
            return;
        }
        // NET horizontal displacement over the window (not the accumulated path
        // length): reordering cancels out, a sustained speed accumulates. The
        // average is the net distance / ticks, robust under high latency.
        if (m.airSpeedTicks == 0) {
            m.airSpeedStartX = m.x;
            m.airSpeedStartZ = m.z;
            m.airSpeedStartY = m.y;
            m.airSpeedMinY = m.y;
            m.airSpeedMaxY = m.y;
        } else {
            if (m.y < m.airSpeedMinY) m.airSpeedMinY = m.y;
            if (m.y > m.airSpeedMaxY) m.airSpeedMaxY = m.y;
        }
        m.airSpeedTicks++;
        m.airSpeedDist = Math.hypot(m.x - m.airSpeedStartX, m.z - m.airSpeedStartZ);
        if (m.airSpeedTicks >= 15) {
            double avg = m.airSpeedDist / m.airSpeedTicks;
            boolean sprint = data.action().sprinting || data.player().isSprinting();
            double max = (sprint ? 0.34D : 0.31D) + m.velocityLen
                    + Math.min(data.connection().ping / 1000.0D, 0.3D) * 0.5D;
            if (avg > max * 1.08D) {
                flag(data, "AS " + fmt(avg) + "/" + fmt(max));
            }
            // GrimAC-style airwalk: sustained airborne horizontal movement with no corresponding fall (the Y
            // stays put or climbs) is walking on invisible ground — LiquidBounce NextGen AirWalk and slow fly
            // modes. A normal jump lands within ~11 ticks (the window never fills); a bunny-hop / jump off a
            // ledge swings the Y by more than half a block inside the window and a fall drops it, so both are
            // excluded by the vertical-span and net-fall conditions.
            double netVert = m.y - m.airSpeedStartY;
            double span = m.airSpeedMaxY - m.airSpeedMinY;
            if (avg > 0.10D && netVert > -0.30D && span < 0.5D) {
                flag(data, "AW " + fmt(avg) + "/" + fmt(netVert));
            }
            m.airSpeedTicks = 0;
            m.airSpeedDist = 0;
        }
    }

    private static String fmt(double d) {
        return String.format("%.3f", d);
    }
}
