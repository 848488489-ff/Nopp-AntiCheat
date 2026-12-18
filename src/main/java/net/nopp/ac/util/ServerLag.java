package net.nopp.ac.util;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Tracks the server tick rate in a version independent way (no reliance on
 * Paper's getTPS()). The checks use this to pause when the server is lagging.
 */
public final class ServerLag {

    private static final int WINDOW = 40;
    private final double[] samples = new double[WINDOW];
    private int index;
    private long lastNanos;

    public void start(JavaPlugin plugin) {
        lastNanos = System.nanoTime();
        new BukkitRunnable() {
            @Override
            public void run() {
                long now = System.nanoTime();
                double deltaMs = (now - lastNanos) / 1_000_000.0D;
                lastNanos = now;
                double tps = deltaMs > 0 ? Math.min(20.0D, 1000.0D / deltaMs) : 20.0D;
                samples[index] = tps;
                index = (index + 1) % WINDOW;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    /** Average TPS over the last second (or fewer samples when just started). */
    public double tps() {
        double sum = 0;
        int n = 0;
        for (int i = 0; i < WINDOW; i++) {
            if (samples[i] > 0) {
                sum += samples[i];
                n++;
            }
        }
        return n == 0 ? 20.0D : sum / n;
    }

    /** True when the server is running well below 20 TPS. */
    public boolean lagging(double minTps) {
        return tps() < minTps;
    }

    public static ServerLag get() {
        return NoppHolder.INSTANCE;
    }

    private static final class NoppHolder {
        static final ServerLag INSTANCE = new ServerLag();
    }
}
