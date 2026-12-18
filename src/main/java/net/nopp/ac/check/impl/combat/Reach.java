package net.nopp.ac.check.impl.combat;

import com.github.retrooper.packetevents.event.PacketEvent;
import com.github.retrooper.packetevents.event.simple.PacketPlayReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType.Play.Client;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity.InteractAction;
import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;
import net.nopp.ac.Nopp;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.Location;

/**
 * Reach check. Measures the distance from the attacker to the attacked player
 * on every attack packet. Vanilla 1.8 reach is 3.0 blocks (to the hitbox),
 * which is ~3.3 center-to-center; anything clearly above that is a reach hack.
 */
public final class Reach extends Check {

    public Reach() {
        super("reach", 'A', CheckType.COMBAT);
    }

    @Override
    public void handlePacket(PlayerData data, PacketEvent event) {
        if (!(event instanceof PacketPlayReceiveEvent)) return;
        PacketPlayReceiveEvent e = (PacketPlayReceiveEvent) event;
        if (e.getPacketType() != Client.INTERACT_ENTITY) return;
        try {
            WrapperPlayClientInteractEntity w = new WrapperPlayClientInteractEntity(e);
            if (w.getAction() != InteractAction.ATTACK) return;
            Player attacker = data.player();
            if (attacker == null) return;
            if (ex(data, ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.TELEPORT,
                    ExemptType.PING, ExemptType.SERVER_LAG, ExemptType.RIDING)) {
                return;
            }
            Player target = playerByEntity(w.getEntityId());
            if (target == null || target == attacker || !target.isOnline()) return;
            // Use the client-declared positions where available: behind Via the
            // server position lags by the whole RTT and would skew the reach.
            double dist = distance(data, target);
            // Vanilla 1.8 reach is 3.0 blocks to the hitbox (~3.3 centre to
            // centre). The ping allowance is capped so a 2s RTT cannot give an
            // unlimited pass.
            double max = 3.3D + Math.min(data.connection().ping / 1000.0D, 0.7D);
            if (dist > max) {
                flag(data, "R " + String.format("%.2f", dist));
            }
        } catch (Throwable ignored) {
        }
    }

    private static double distance(PlayerData attacker, Player target) {
        PlayerData.MoveData m = attacker.move();
        PlayerData td = Nopp.get().data().get(target);
        if (td != null) {
            PlayerData.MoveData tm = td.move();
            return Math.sqrt(sq(tm.x - m.x) + sq(tm.y - m.y) + sq(tm.z - m.z));
        }
        Location l = target.getLocation();
        return Math.sqrt(sq(l.getX() - m.x) + sq(l.getY() - m.y) + sq(l.getZ() - m.z));
    }

    private static double sq(double d) {
        return d * d;
    }

    private static Player playerByEntity(int entityId) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getEntityId() == entityId) return p;
        }
        return null;
    }
}
