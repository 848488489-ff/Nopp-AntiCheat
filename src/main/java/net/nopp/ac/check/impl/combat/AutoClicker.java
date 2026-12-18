package net.nopp.ac.check.impl.combat;

import com.github.retrooper.packetevents.event.PacketEvent;
import com.github.retrooper.packetevents.event.simple.PacketPlayReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType.Play.Client;
import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * AutoClicker check. A human clicks around 9-11 times per second at most; an
 * autoclicker runs at 14+ CPS with very low variance. Flagged on sustained
 * high CPS.
 */
public final class AutoClicker extends Check {

    public AutoClicker() {
        super("autoclicker", 'D', CheckType.COMBAT);
    }

    @Override
    public void handlePacket(PlayerData data, PacketEvent event) {
        if (!(event instanceof PacketPlayReceiveEvent)) return;
        PacketPlayReceiveEvent e = (PacketPlayReceiveEvent) event;
        if (e.getPacketType() != Client.ANIMATION) return;
        if (ex(data, ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.TELEPORT,
                ExemptType.PING, ExemptType.SERVER_LAG)) {
            return;
        }
        PlayerData.CombatData c = data.combat();
        if (c.cps >= 15.0D) {
            flag(data, "C " + (int) c.cps);
        }
    }
}
