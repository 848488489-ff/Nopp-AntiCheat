package net.nopp.ac.check.impl.movement;

import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;
import net.nopp.ac.util.Potions;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

/**
 * Flight check. Simulates the vanilla gravity curve and compares every air
 * tick against the prediction:
 *  - a jump higher than physics allows,
 *  - an upward acceleration while in the air (a "fly" that adds height),
 *  - hovering in place without falling (levitation-less hover).
 * On a confirmed violation the movement processor pulls the player back.
 */
public final class Fly extends Check {

    public Fly() {
        super("fly", 'A', CheckType.MOVEMENT);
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

        Player p = data.player();
        // Levitation and slow falling legitimately change the vertical curve.
        int lev = Potions.amplifierByName(p, "LEVITATION");
        int slowFall = Potions.amplifierByName(p, "SLOW_FALLING");
        if (lev >= 0 || slowFall >= 0) return;

        // Ping tolerance is capped: a high ping must never give an unlimited
        // pass (a steady climb of 0.5 would be swallowed by a 2s "tolerance").
        // The vertical knockback the server applied is tolerated (a legit hit
        // flings the player up); the horizontal velocityLen is NOT added here
        // so a knockback boost that rides the hit keeps its vertical speed.
        double tol = 0.04D + Math.min(data.connection().ping / 1000.0D, 0.3D) + Math.abs(m.kbY);

        if (m.realGround) {
            m.hoverTicks = 0;
            m.airNetVert = 0;
            return;
        }

        if (m.lastRealGround) {
            // First air tick: a jump or a walk-off. Allow the jump height plus boost.
            m.airNetVert = 0;
            double jumpAmp = Potions.amplifier(p, PotionEffectType.JUMP);
            double maxRise = 0.42D + (jumpAmp >= 0 ? 0.15D * (jumpAmp + 1) : 0) + tol + m.kbY;
            if (m.vertDelta > maxRise) {
                flag(data, "J " + String.format("%.3f", m.vertDelta));
            }
            return;
        }

        // In air: accumulate the NET vertical displacement. Reordering cancels
        // out (a jittered packet does not actually change where the player is),
        // while a sustained climb accumulates far beyond the ~1.3 block a jump
        // can ever rise. A jump never fires this; a fly does.
        m.airNetVert += m.vertDelta;
        if (m.simAirTicks > 12 && m.airNetVert > 1.5D + Math.abs(m.kbY)) {
            flag(data, "NV " + String.format("%.3f", m.airNetVert));
            m.airNetVert = 0;
        }

        // Per-packet prediction compare. Only sane-sized deltas (<= 1 block):
        // a reordered high-ping packet can produce a huge delta that has
        // nothing to do with the real move (handled by the net displacement).
        if (Math.abs(m.vertDelta) <= 1.0D && m.vertDelta > m.predictedVert + tol) {
            flag(data, "V " + String.format("%.3f", m.vertDelta) + "/" + String.format("%.3f", m.predictedVert));
        }

        // Hover: no vertical movement while in the air for a long time.
        if (Math.abs(m.vertDelta) < 0.005D) {
            m.hoverTicks++;
            if (m.hoverTicks > 30 && m.simAirTicks > 30) {
                flag(data, "H");
            }
        } else {
            m.hoverTicks = 0;
        }
    }
}
