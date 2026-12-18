package net.nopp.ac.check.impl.player;

import com.github.retrooper.packetevents.event.PacketEvent;
import com.github.retrooper.packetevents.event.simple.PacketPlayReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType.Play.Client;
import com.github.retrooper.packetevents.protocol.player.DiggingAction;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * FastBreak check. Digging a block requires at least a few ticks of breaking
 * progress. Completing a dig almost instantly after starting one (within the
 * same tick or the next) is impossible without a fast-break hack. Also flags
 * a very high finished-dig rate.
 */
public final class FastBreak extends Check {

    public FastBreak() {
        super("fastbreak", 'C', CheckType.PLAYER);
    }

    @Override
    public void handlePacket(PlayerData data, PacketEvent event) {
        if (!(event instanceof PacketPlayReceiveEvent)) return;
        PacketPlayReceiveEvent e = (PacketPlayReceiveEvent) event;
        if (e.getPacketType() != Client.PLAYER_DIGGING) return;
        if (ex(data, ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.TELEPORT,
                ExemptType.PING, ExemptType.SERVER_LAG, ExemptType.USING_ITEM)) {
            return;
        }
        try {
            WrapperPlayClientPlayerDigging w = new WrapperPlayClientPlayerDigging(e);
            DiggingAction action = w.getAction();
            PlayerData.ActionData a = data.action();
            int tick = data.move().moveTick;
            if (action == DiggingAction.FINISHED_DIGGING) {
                int sinceStart = tick - a.lastDigStartTick;
                // Instant break: finished in the same or the next tick as start.
                if (sinceStart <= 1 && a.lastDigStartTick > 0) {
                    flag(data, "I " + sinceStart);
                }
                int sinceLast = tick - a.lastBreakTick;
                if (sinceLast <= 1 && a.lastBreakTick > 0) {
                    flag(data, "R");
                }
                a.lastBreakTick = tick;
            }
        } catch (Throwable ignored) {
        }
    }
}
