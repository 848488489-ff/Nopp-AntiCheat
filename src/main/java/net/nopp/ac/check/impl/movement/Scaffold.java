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
 * Scaffold check. The classic scaffold cheat places blocks below the feet
 * while moving, so the player walks over air on a trail of blocks it just
 * placed. Detected by: placing recently + moving horizontally + not on the
 * ground + no solid block under the feet.
 */
public final class Scaffold extends Check {

    public Scaffold() {
        super("scaffold", 'E', CheckType.MOVEMENT);
    }

    @Override
    public void handleMove(PlayerData data) {
        PlayerData.MoveData m = data.move();
        if (!m.positionChanged) return;
        if (ex(data, ExemptType.TELEPORT, ExemptType.VELOCITY, ExemptType.WATER, ExemptType.LAVA,
                ExemptType.WEB, ExemptType.CLIMBABLE, ExemptType.SLIME, ExemptType.FLYING,
                ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.RIDING, ExemptType.PING,
                ExemptType.SERVER_LAG)) {
            return;
        }
        Player p = data.player();
        int sincePlace = m.moveTick - data.action().lastPlaceTick;
        if (sincePlace > 4) return;

        Block feet = p.getLocation().getBlock();
        Material feetType = feet.getType();
        Block below = feet.getRelative(0, -1, 0);
        boolean floor = Mat.isStandable(below) || Mat.isStepable(below.getType())
                || Mat.isLiquid(below.getType()) || Mat.isWeb(below.getType());

        boolean moving = m.horizDelta > 0.05D;
        boolean inAir = !m.onGround || (m.onGround && !floor);

        if (moving && inAir && (Mat.isAir(feetType) || Mat.isStepable(feetType))) {
            flag(data, "S " + String.format("%.3f", m.horizDelta));
        }
    }
}
