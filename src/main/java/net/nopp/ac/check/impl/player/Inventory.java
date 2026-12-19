package net.nopp.ac.check.impl.player;

import com.github.retrooper.packetevents.event.PacketEvent;
import com.github.retrooper.packetevents.event.simple.PacketPlayReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType.Play.Client;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientClickWindow;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientClickWindow.WindowClickType;
import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * Inventory check: the InvManager ("backpack sorter") and ChestStealer ("auto steal chest") modules of a hack
 * client click with a 0ms delay — start delay, stop delay and close delay are all 0 — so window clicks arrive in
 * tight bursts far faster than a human can move items. A sorter works the player's own inventory (window 0), a
 * stealer empties a container (window != 0). Flags an interval burst (< 30 ms between clicks, several in a row)
 * or a sustained high CPS. Drag and double-click bursts (which legitimately send several packets) are skipped.
 */
public final class Inventory extends Check {
    private static final long MIN_INTERVAL = 30;
    private static final int MIN_BURST = 4;
    private static final int NORMAL_CPS = 18;

    private final long[] clicks = new long[64];
    private int head, count;
    private long lastMs;

    public Inventory() {
        super("inventory", 'I', CheckType.INVENTORY);
    }

    @Override
    public void handlePacket(PlayerData data, PacketEvent event) {
        if (!(event instanceof PacketPlayReceiveEvent)) return;
        PacketPlayReceiveEvent e = (PacketPlayReceiveEvent) event;
        if (e.getPacketType() != Client.CLICK_WINDOW) return;
        if (ex(data, ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.TELEPORT,
                ExemptType.PING, ExemptType.SERVER_LAG)) {
            return;
        }
        WrapperPlayClientClickWindow w;
        try {
            w = new WrapperPlayClientClickWindow(e);
        } catch (Throwable t) {
            return;
        }
        WindowClickType type = w.getWindowClickType();
        // a drag paints several slots and a double-click collects a stack: legit bursts, skip both
        if (type == WindowClickType.QUICK_CRAFT || type == WindowClickType.PICKUP_ALL) return;

        long now = System.currentTimeMillis();
        long prev = lastMs;
        lastMs = now;
        clicks[head & 63] = now;
        head++;
        if (count < 64) count++;

        String kind = w.getWindowId() != 0 ? "stealer" : "sorter";
        if (prev != 0 && now - prev < MIN_INTERVAL && burst(now) >= MIN_BURST) {
            flag(data, kind + " iv=" + (now - prev) + "ms");
        } else if (cps(now) > NORMAL_CPS) {
            flag(data, kind + " cps=" + cps(now));
        }
    }

    /** Clicks inside the last 150 ms (a 0ms-delay module sends many). */
    private int burst(long now) {
        int n = 0;
        for (int i = 0; i < count; i++) {
            long t = clicks[(head - 1 - i + 64) & 63];
            if (now - t <= 150) n++;
            else break;
        }
        return n;
    }

    /** Clicks inside the last second. */
    private int cps(long now) {
        int n = 0;
        for (int i = 0; i < count; i++) {
            long t = clicks[(head - 1 - i + 64) & 63];
            if (now - t <= 1000) n++;
            else break;
        }
        return n;
    }
}
