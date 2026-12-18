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
 * Jesus check. The player reports onGround while standing on the surface of
 * water (air above, water below, more water under that) - walking on water.
 */
public final class Jesus extends Check {

    public Jesus() {
        super("jesus", 'D', CheckType.MOVEMENT);
    }

    @Override
    public void handleMove(PlayerData data) {
        PlayerData.MoveData m = data.move();
        if (!m.positionChanged) return;
        if (!m.onGround || m.lastOnGround) return;
        if (ex(data, ExemptType.TELEPORT, ExemptType.VELOCITY, ExemptType.LAVA, ExemptType.WEB,
                ExemptType.CLIMBABLE, ExemptType.SLIME, ExemptType.FLYING, ExemptType.CREATIVE,
                ExemptType.SPECTATOR, ExemptType.RIDING, ExemptType.SWIMMING, ExemptType.ELYTRA,
                ExemptType.PING, ExemptType.SERVER_LAG)) {
            return;
        }
        Player p = data.player();
        Block feet = p.getLocation().getBlock();
        Material feetType = feet.getType();
        Block below = feet.getRelative(0, -1, 0);
        Block below2 = below.getRelative(0, -1, 0);
        boolean airAtFeet = Mat.isAir(feetType) || Mat.isStepable(feetType);
        if (airAtFeet && Mat.isWater(below.getType()) && Mat.isWater(below2.getType())) {
            flag(data, "W");
        }
    }
}
