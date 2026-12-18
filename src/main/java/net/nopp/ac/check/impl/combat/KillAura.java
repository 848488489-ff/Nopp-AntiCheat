package net.nopp.ac.check.impl.combat;

import com.github.retrooper.packetevents.event.PacketEvent;
import com.github.retrooper.packetevents.event.simple.PacketPlayReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType.Play.Client;
import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * KillAura check. A kill aura hits several different entities in a short
 * window (2 seconds). Counting distinct targets catches multi-aura and the
 * "attack everything nearby" variants.
 */
public final class KillAura extends Check {

    public KillAura() {
        super("killaura", 'C', CheckType.COMBAT);
    }

    @Override
    public void handlePacket(PlayerData data, PacketEvent event) {
        if (!(event instanceof PacketPlayReceiveEvent)) return;
        PacketPlayReceiveEvent e = (PacketPlayReceiveEvent) event;
        if (e.getPacketType() != Client.INTERACT_ENTITY) return;
        if (ex(data, ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.TELEPORT,
                ExemptType.PING, ExemptType.SERVER_LAG, ExemptType.RIDING)) {
            return;
        }
        PlayerData.CombatData c = data.combat();
        int tick = data.move().moveTick;
        // Reset the window when it has been stale.
        if (tick - c.lastTargetSwitchTick > 40) {
            c.targetCount = 0;
        }
        if (c.targetCount >= 4 && tick - c.lastTargetSwitchTick <= 40) {
            flag(data, "M " + c.targetCount);
            c.targetCount = 0;
        }
    }
}
