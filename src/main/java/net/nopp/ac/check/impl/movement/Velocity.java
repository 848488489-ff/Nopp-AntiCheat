package net.nopp.ac.check.impl.movement;

import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * Velocity check. While a server-applied velocity (knockback) is active, the
 * player's horizontal movement is allowed to exceed the normal maximum by the
 * knockback contribution. If they move faster than knockback + normal speed
 * allows, they are adding their own movement on top (velocity + speed hack).
 */
public final class Velocity extends Check {

    public Velocity() {
        super("velocity", 'C', CheckType.MOVEMENT);
    }

    @Override
    public void handleMove(PlayerData data) {
        PlayerData.MoveData m = data.move();
        if (!m.positionChanged) return;
        if (m.velocityTicks <= 0) return;
        if (ex(data, ExemptType.TELEPORT, ExemptType.WATER, ExemptType.LAVA, ExemptType.WEB,
                ExemptType.CLIMBABLE, ExemptType.SLIME, ExemptType.FLYING, ExemptType.CREATIVE,
                ExemptType.SPECTATOR, ExemptType.RIDING, ExemptType.PING, ExemptType.SERVER_LAG)) {
            return;
        }
        boolean sprint = data.action().sprinting || data.player().isSprinting();
        double normal = sprint ? 0.2863D : 0.2158D;
        double allowed = normal + m.velocityLen + noppTol(data);
        // Cap the delta: a reordered high-ping packet can exceed this and has
        // nothing to do with the knockback; the net-displacement SpeedA window
        // handles sustained overspeed. A knockback boost (hurt boost) rides
        // within this band and is caught.
        if (m.horizDelta > allowed && m.horizDelta < 4.0D) {
            flag(data, "V " + String.format("%.3f", m.horizDelta) + "/" + String.format("%.3f", allowed));
        }
    }

    private static double noppTol(PlayerData data) {
        return net.nopp.ac.Nopp.get().config().movementTolerance
                + net.nopp.ac.Nopp.get().config().pingTolerance * (data.connection().ping / 100.0D);
    }
}
