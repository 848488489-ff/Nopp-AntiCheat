package net.nopp.ac.check.impl.player;

import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * BadPackets check. Validates the movement packet stream itself: impossible
 * coordinates, non-finite deltas, vertical jumps above the physical maximum
 * and onGround claims that contradict the movement. The movement processor
 * already resets on giant jumps; this check flags the borderline ones.
 */
public final class BadPackets extends Check {

    public BadPackets() {
        super("badpackets", 'A', CheckType.PLAYER);
    }

    @Override
    public void handleMove(PlayerData data) {
        PlayerData.MoveData m = data.move();
        if (!m.positionChanged) return;
        if (ex(data, ExemptType.TELEPORT, ExemptType.VELOCITY, ExemptType.WATER, ExemptType.LAVA,
                ExemptType.CLIMBABLE, ExemptType.SLIME, ExemptType.FLYING, ExemptType.CREATIVE,
                ExemptType.SPECTATOR, ExemptType.RIDING, ExemptType.SWIMMING, ExemptType.ELYTRA,
                ExemptType.PING, ExemptType.SERVER_LAG, ExemptType.JOIN)) {
            return;
        }

        // Non-finite coordinates (already resets in the processor, but flag anyway).
        if (!Double.isFinite(m.x) || !Double.isFinite(m.y) || !Double.isFinite(m.z)) {
            flag(data, "NAN");
            return;
        }

        // NOTE: no per-packet vertical threshold here. Under high latency the
        // packet stream reorders and a single-packet delta can be several
        // blocks with no cheating involved; that belongs to the net-displacement
        // logic in the Fly check. Only a clearly impossible onGround claim is
        // caught (capped so a reordered packet is not misread as a spoof).

        // onGround while moving up fast (ground spoof), capped for reordering.
        if (m.onGround && m.vertDelta > 0.5D && m.vertDelta <= 2.0D) {
            flag(data, "G " + String.format("%.3f", m.vertDelta));
        }

        // Many packets in one tick (position split into rotation-only packets).
        if (m.packetsThisMoveTick > 4) {
            flag(data, "P " + m.packetsThisMoveTick);
        }
    }
}
