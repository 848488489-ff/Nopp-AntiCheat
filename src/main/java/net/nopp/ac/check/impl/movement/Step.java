package net.nopp.ac.check.impl.movement;

import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * Step check. Vanilla step height is 0.5 (0.6 for stairs/slabs). Climbing
 * more than that while grounded, without jumping, is a step cheat.
 */
public final class Step extends Check {

    public Step() {
        super("step", 'C', CheckType.MOVEMENT);
    }

    @Override
    public void handleMove(PlayerData data) {
        PlayerData.MoveData m = data.move();
        if (!m.positionChanged) return;
        if (!m.onGround || m.lastOnGround) return;
        if (ex(data, ExemptType.TELEPORT, ExemptType.VELOCITY, ExemptType.WATER, ExemptType.LAVA,
                ExemptType.WEB, ExemptType.CLIMBABLE, ExemptType.SLIME, ExemptType.FLYING,
                ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.RIDING, ExemptType.PING,
                ExemptType.SERVER_LAG)) {
            return;
        }
        // A grounded rise above the step height is only possible with stairs/slabs
        // or a jump boost; anything above is a step cheat. Allow a small buffer.
        if (m.vertDelta > 0.65D && m.horizDelta < 0.5D) {
            flag(data, "S " + String.format("%.3f", m.vertDelta));
        }
    }
}
