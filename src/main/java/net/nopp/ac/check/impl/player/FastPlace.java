package net.nopp.ac.check.impl.player;

import com.github.retrooper.packetevents.event.PacketEvent;
import com.github.retrooper.packetevents.event.simple.PacketPlayReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType.Play.Client;
import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * FastPlace check. In vanilla a placement is at most once every few ticks.
 * Placing a block every tick or faster, sustained, is a fast-place hack.
 */
public final class FastPlace extends Check {

    public FastPlace() {
        super("fastplace", 'D', CheckType.PLAYER);
    }

    @Override
    public void handlePacket(PlayerData data, PacketEvent event) {
        if (!(event instanceof PacketPlayReceiveEvent)) return;
        PacketPlayReceiveEvent e = (PacketPlayReceiveEvent) event;
        if (e.getPacketType() != Client.PLAYER_BLOCK_PLACEMENT) return;
        if (ex(data, ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.TELEPORT,
                ExemptType.PING, ExemptType.SERVER_LAG, ExemptType.RIDING)) {
            return;
        }
        PlayerData.ActionData a = data.action();
        int tick = data.move().moveTick;
        int since = tick - a.lastPlaceTick;
        if (since <= 1 && a.lastPlaceTick > 0) {
            flag(data, "P");
        }
        a.lastPlaceTick = tick;
    }
}
