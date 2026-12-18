package net.nopp.ac;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerCommon;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import net.nopp.ac.check.CheckRegistry;
import net.nopp.ac.listener.NoppBukkitListener;
import net.nopp.ac.listener.NoppPacketListener;
import net.nopp.ac.util.ServerLag;
import net.nopp.ac.util.Version;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Nopp anticheat plugin entry point.
 */
public final class NoppPlugin extends JavaPlugin {

    private PacketListenerCommon packetListener;
    private Nopp nopp;

    @Override
    public void onEnable() {
        nopp = new Nopp(this);
        nopp.config().load();
        Version.init();
        ServerLag.get().start(this);

        getServer().getPluginManager().registerEvents(new NoppBukkitListener(), this);

        packetListener = PacketEvents.getAPI().getEventManager()
                .registerListener(new NoppPacketListener());

        getCommand("nopp").setExecutor(new net.nopp.ac.command.NoppCommand());

        new BukkitRunnable() {
            @Override
            public void run() {
                NoppBukkitListener.tick();
            }
        }.runTaskTimer(this, 1L, 1L);

        getLogger().info("Nopp " + getDescription().getVersion()
                + " enabled on server version " + Version.releaseName()
                + " (checks: " + CheckRegistry.create().size() + ")");
    }

    @Override
    public void onDisable() {
        if (packetListener != null) {
            try {
                PacketEvents.getAPI().getEventManager().unregisterListener(packetListener);
            } catch (Throwable ignored) {
            }
            packetListener = null;
        }
        getLogger().info("Nopp disabled.");
    }
}
