package net.nopp.ac.processor;

import net.nopp.ac.data.PlayerData;

/**
 * Tracks attacks, swings and target switches for the combat checks.
 */
public final class CombatProcessor {

    public void onAttack(PlayerData data, int entityId) {
        PlayerData.CombatData c = data.combat();
        PlayerData.MoveData m = data.move();
        c.lastTargetX = c.targetX;
        c.lastTargetY = c.targetY;
        c.lastTargetZ = c.targetZ;
        // A target switch is a NEW entity id. Only then bump the distinct-target
        // counter and the switch tick; otherwise the same target being hit
        // repeatedly must not look like a multi-target aura.
        if (entityId != c.targetEntityId) {
            c.targetEntityId = entityId;
            c.lastTargetSwitchTick = m.moveTick;
            c.targetCount++;
        }
        c.lastAttackTick = m.moveTick;
        c.attackTicks = 0;
        c.hitTicks = 0;
        int second = m.moveTick / 20;
        if (second != c.secondStartTick) {
            c.secondStartTick = second;
            c.attacksThisSecond = 0;
        }
        c.attacksThisSecond++;
    }

    public void onSwing(PlayerData data) {
        PlayerData.CombatData c = data.combat();
        PlayerData.MoveData m = data.move();
        c.swings[c.swingIndex & 63] = System.currentTimeMillis();
        c.swingIndex++;
        int second = m.moveTick / 20;
        if (second != c.secondSwingStartTick) {
            c.secondSwingStartTick = second;
            c.swingsThisSecond = 0;
        }
        c.swingsThisSecond++;
        if (c.swingIndex >= 20) {
            // CPS over the last second.
            long now = System.currentTimeMillis();
            int count = 0;
            for (int i = 0; i < 64; i++) {
                long t = c.swings[i];
                if (t != 0 && now - t <= 1000L) count++;
            }
            c.cps = count;
        }
    }

    /** Whether the player is attacking right now (recent attack packets). */
    public boolean attacking(PlayerData data, int windowTicks) {
        PlayerData.CombatData c = data.combat();
        PlayerData.MoveData m = data.move();
        return m.moveTick - c.lastAttackTick < windowTicks;
    }
}
