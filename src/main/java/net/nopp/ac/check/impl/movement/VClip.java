package net.nopp.ac.check.impl.movement;

import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * VClip check. A vertical teleport of several blocks in a single tick with
 * almost no horizontal movement (the "vclip" cheat). Teleports of 3+ blocks
 * are handled as real teleports by the movement processor; this check catches
 * the 2-3 block instant vertical moves.
 */
public final class VClip extends Check {

    public VClip() {
        super("vclip", 'F', CheckType.MOVEMENT);
    }

    @Override
    public void handleMove(PlayerData data) {
        PlayerData.MoveData m = data.move();
        if (!m.positionChanged) return;
        if (ex(data, ExemptType.TELEPORT, ExemptType.VELOCITY, ExemptType.WATER, ExemptType.LAVA,
                ExemptType.CLIMBABLE, ExemptType.FLYING, ExemptType.CREATIVE, ExemptType.SPECTATOR,
                ExemptType.RIDING, ExemptType.PING, ExemptType.SERVER_LAG, ExemptType.SWIMMING)) {
            return;
        }
        double abs = Math.abs(m.vertDelta);
        if (abs > 2.0D && abs < 3.0D && m.horizDelta < 0.5D) {
            flag(data, "V " + String.format("%.2f", m.vertDelta));
        }
    }
}
