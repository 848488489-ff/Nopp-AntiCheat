package net.nopp.ac.processor;

import net.nopp.ac.data.PlayerData;
import net.nopp.ac.util.Mth;

/**
 * Tracks yaw/pitch deltas and feeds the aim statistics (gcd, movement ratio).
 */
public final class RotationProcessor {

    public void handleRotation(PlayerData data, float yaw, float pitch) {
        PlayerData.RotationData r = data.rotation();
        r.lastYaw = r.yaw;
        r.lastPitch = r.pitch;
        r.yaw = yaw;
        r.pitch = pitch;
        double dyaw = Mth.wrap180(yaw - r.lastYaw);
        double dpitch = pitch - r.lastPitch;
        r.lastDeltaYaw = r.deltaYaw;
        r.lastDeltaPitch = r.deltaPitch;
        r.deltaYaw = dyaw;
        r.deltaPitch = dpitch;
        r.rotationTicks++;

        if (Math.abs(dyaw) > 0.001D || Math.abs(dpitch) > 0.001D) {
            if (r.samples == 0) {
                r.gcdYaw = Math.abs(dyaw);
                r.gcdPitch = Math.abs(dpitch);
            } else {
                r.gcdYaw = Mth.gcd(r.gcdYaw, Math.abs(dyaw));
                r.gcdPitch = Mth.gcd(r.gcdPitch, Math.abs(dpitch));
            }
            r.totalYaw += Math.abs(dyaw);
            r.totalPitch += Math.abs(dpitch);
            r.samples++;
        }
    }

    public void reset(PlayerData data) {
        PlayerData.RotationData r = data.rotation();
        r.gcdYaw = 0;
        r.gcdPitch = 0;
        r.totalYaw = 0;
        r.totalPitch = 0;
        r.samples = 0;
    }
}
