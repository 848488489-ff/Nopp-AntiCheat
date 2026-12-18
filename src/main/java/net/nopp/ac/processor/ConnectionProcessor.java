package net.nopp.ac.processor;

import net.nopp.ac.data.PlayerData;

/**
 * Tracks ping (via keep-alive RTT) and packet rate for the timer check.
 */
public final class ConnectionProcessor {

    public void onKeepAlive(PlayerData data, long nowNanos) {
        PlayerData.ConnectionData c = data.connection();
        if (c.lastKeepAliveNanos != 0) {
            long rtt = nowNanos - c.lastKeepAliveNanos;
            double ms = rtt / 1_000_000.0D;
            if (ms > 0 && ms < 10_000) {
                // smoothed ping
                c.ping = c.ping == 0 ? ms : c.ping * 0.8D + ms * 0.2D;
            }
        }
        c.lastKeepAliveNanos = nowNanos;
        c.keepAliveTicks++;
    }

    public void onPacket(PlayerData data, int tick) {
        PlayerData.ConnectionData c = data.connection();
        int second = tick / 20;
        if (second != c.secondStartTick) {
            c.secondStartTick = second;
            c.maxPacketsThisSecond = c.packetsThisSecond;
            c.packetsThisSecond = 0;
        }
        c.packetsThisSecond++;
    }
}
