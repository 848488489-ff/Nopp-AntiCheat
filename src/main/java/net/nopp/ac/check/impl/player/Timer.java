package net.nopp.ac.check.impl.player;

import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckType;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.manager.ExemptType;

/**
 * Timer check. A vanilla client sends one movement packet per tick (sometimes
 * two when position and rotation are split). A timer hack sends many more
 * movement packets per second. This check watches the packet rate over each
 * second and flags a sustained rate far above the normal maximum.
 */
public final class Timer extends Check {

    public Timer() {
        super("timer", 'B', CheckType.PLAYER);
    }

    @Override
    public void handleTick(PlayerData data) {
        if (ex(data, ExemptType.TELEPORT, ExemptType.FLYING,
                ExemptType.CREATIVE, ExemptType.SPECTATOR, ExemptType.RIDING,
                ExemptType.PING, ExemptType.SERVER_LAG, ExemptType.JOIN)) {
            return;
        }
        PlayerData.ConnectionData c = data.connection();
        // Normal movement tops out near 40 packets/s (20 position + 20 rotation).
        // A timer hack commonly pushes this to 80-120.
        if (c.packetsThisSecond > 55) {
            flag(data, "T " + c.packetsThisSecond + "/s");
        }
    }
}
