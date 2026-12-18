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
 * NoFall / landing spoof check. The client reports onGround=true while the
 * player is still high in the air (no solid floor under the feet), which is
 * how NoFall is used to negate fall damage.
 */
public final class NoFall extends Check {

    public NoFall() {
        super("nofall", 'B', CheckType.MOVEMENT);
    }

    @Override
    public void handleMove(PlayerData data) {
        PlayerData.MoveData m = data.move();
        if (!m.positionChanged) return;
        if (ex(data, ExemptType.TELEPORT, ExemptType.VELOCITY, ExemptType.WATER, ExemptType.LAVA,
                ExemptType.WEB, ExemptType.CLIMBABLE, ExemptType.SLIME, ExemptType.FLYING,
                ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.RIDING, ExemptType.SWIMMING,
                ExemptType.ELYTRA, ExemptType.PING, ExemptType.SERVER_LAG, ExemptType.JOIN)) {
            return;
        }
        if (!m.onGround) return;

        // Claiming ground while moving up is always impossible without a jump boost.
        if (m.vertDelta > 0.5D && !m.lastOnGround) {
            flag(data, "L " + String.format("%.3f", m.vertDelta));
            return;
        }

        // Landing: onGround=true while the block under the feet is not a floor.
        if (!m.lastOnGround && m.airTicks > 2) {
            Player p = data.player();
            Block below = p.getLocation().getBlock().getRelative(0, -1, 0);
            Material type = below.getType();
            boolean floor = Mat.isStandable(below) || Mat.isStepable(type) || Mat.isLiquid(type);
            if (!floor && !Mat.isWeb(type)) {
                flag(data, "A");
            }
        }
    }
}
