package net.nopp.ac.check.impl.movement;

import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;
import net.nopp.ac.util.Mat;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

/**
 * GroundSpoof check. The client reports onGround=true for many ticks while
 * there is no floor under the feet (the player is actually floating).
 */
public final class GroundSpoof extends Check {

    public GroundSpoof() {
        super("groundspoof", 'G', CheckType.MOVEMENT);
    }

    @Override
    public void handleMove(PlayerData data) {
        PlayerData.MoveData m = data.move();
        if (!m.positionChanged) return;
        if (ex(data, ExemptType.TELEPORT, ExemptType.VELOCITY, ExemptType.WATER, ExemptType.LAVA,
                ExemptType.WEB, ExemptType.CLIMBABLE, ExemptType.SLIME,
                ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.RIDING, ExemptType.PING,
                ExemptType.SERVER_LAG)) {
            return;
        }
        if (!m.onGround) {
            m.strafeTicks = 0;
            return;
        }
        // onGround=true but no real floor below: the client is spoofing ground
        // while actually airborne (vanilla fly). Count it.
        if (m.hasFloorBelow) {
            m.strafeTicks = 0;
            return;
        }
        m.strafeTicks++;
        if (m.strafeTicks > 8) {
            flag(data, "G");
        }
    }
}
