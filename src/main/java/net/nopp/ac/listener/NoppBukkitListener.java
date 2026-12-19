package net.nopp.ac.listener;

import net.nopp.ac.Nopp;
import net.nopp.ac.check.Check;
import net.nopp.ac.data.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

/**
 * Bukkit-side lifecycle: data creation/removal and teleport handling.
 */
public final class NoppBukkitListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent e) {
        // PlayerData now initialises its own check instances; just tick it.
        PlayerData data = Nopp.get().data().get(e.getPlayer());
        if (Nopp.get().config().scanByDefault) data.scanned = true;
        data.tick();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent e) {
        Nopp.get().data().remove(e.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent e) {
        PlayerData data = Nopp.get().data().get(e.getPlayer());
        if (data != null) Nopp.get().movement().onServerTeleport(data);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onRespawn(PlayerRespawnEvent e) {
        PlayerData data = Nopp.get().data().get(e.getPlayer());
        if (data != null) Nopp.get().movement().onServerTeleport(data);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onWorldChange(PlayerChangedWorldEvent e) {
        PlayerData data = Nopp.get().data().get(e.getPlayer());
        if (data != null) Nopp.get().movement().onServerTeleport(data);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onGameModeChange(PlayerGameModeChangeEvent e) {
        PlayerData data = Nopp.get().data().get(e.getPlayer());
        if (data != null) {
            Nopp.get().movement().onServerTeleport(data);
            Nopp.get().rotation().reset(data);
        }
    }

    /** Called once per server tick: decay timers and clean check levels. */
    public static void tick() {
        Nopp n = Nopp.get();
        for (PlayerData data : n.data().all()) {
            if (!data.online()) continue;
            data.tick();
            n.movement().handleTick(data);
            if (data.ticks() % 20 == 0) {
                boolean clean = data.ticks() - data.move().lastFlagTick > 20;
                if (clean) {
                    for (Check check : data.checks().values()) check.decay(check.decayPerSecond());
                }
            }
            for (Check check : data.checks().values()) check.handleTick(data);
        }
    }
}
