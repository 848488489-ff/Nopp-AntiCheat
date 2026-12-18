package net.nopp.ac.check.impl.combat;

import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * Aim check. A human mouse produces rotation deltas with a small greatest
 * common divisor (the mouse increments are fine-grained). An aimbot snaps in
 * fixed increments, so the gcd of the deltas is much larger. Flagged only
 * while the player is attacking, to avoid false positives on normal turning.
 */
public final class Aim extends Check {

    public Aim() {
        super("aim", 'B', CheckType.COMBAT);
    }

    @Override
    public void handleMove(PlayerData data) {
        PlayerData.RotationData r = data.rotation();
        if (r.samples < 12) return;
        if (ex(data, ExemptType.TELEPORT, ExemptType.PING, ExemptType.SERVER_LAG,
                ExemptType.SPECTATOR)) {
            return;
        }
        PlayerData.CombatData c = data.combat();
        boolean attacking = data.move().moveTick - c.lastAttackTick < 25;
        if (!attacking) return;

        if (r.gcdYaw > 1.2D && r.gcdPitch > 1.2D) {
            flag(data, "G " + String.format("%.2f", r.gcdYaw));
        }
        // Instant 90+ degree snaps while attacking.
        if (Math.abs(r.deltaYaw) > 90.0D) {
            flag(data, "S " + String.format("%.1f", r.deltaYaw));
        }
    }
}
