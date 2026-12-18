package net.nopp.ac.util;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.server.ServerVersion;

/**
 * Server version helper backed by PacketEvents (works for every supported
 * server version, 1.7.10 up to the newest).
 */
public final class Version {

    private static ServerVersion current;

    private Version() {
    }

    public static void init() {
        current = PacketEvents.getAPI().getServerManager().getVersion();
    }

    public static ServerVersion current() {
        return current;
    }

    public static boolean isNewerThan(ServerVersion v) {
        return current != null && current.isNewerThan(v);
    }

    public static boolean isOlderThan(ServerVersion v) {
        return current != null && current.isOlderThan(v);
    }

    public static boolean isNewerOrEqual(ServerVersion v) {
        return current != null && current.isNewerThanOrEquals(v);
    }

    public static boolean atLeast1_9() {
        return isNewerOrEqual(ServerVersion.V_1_9);
    }

    public static boolean atLeast1_13() {
        return isNewerOrEqual(ServerVersion.V_1_13);
    }

    public static String releaseName() {
        return current == null ? "unknown" : current.getReleaseName();
    }
}
