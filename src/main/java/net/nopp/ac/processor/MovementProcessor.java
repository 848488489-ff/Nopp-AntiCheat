package net.nopp.ac.processor;

import net.nopp.ac.Nopp;
import net.nopp.ac.check.Check;
import net.nopp.ac.check.impl.exploit.Crash;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.util.Mat;
import net.nopp.ac.util.Mth;
import net.nopp.ac.util.Physics;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

/**
 * The movement core. Consumes every player movement packet, computes deltas,
 * keeps the ground/velocity/simulation state and runs the movement checks.
 * It also owns the "setback" (pull back to the last valid position).
 */
public final class MovementProcessor {

    private final Nopp nopp;

    public MovementProcessor(Nopp nopp) {
        this.nopp = nopp;
    }

    /** Called by the packet listener for every flying/position/rotation packet. */
    public void handleMove(PlayerData data, double nx, double ny, double nz,
                           boolean hasPos, boolean hasRot, boolean ground) {
        Player p = data.player();
        if (p == null || !p.isOnline()) return;
        PlayerData.MoveData m = data.move();

        // Bad packets: impossible coordinates. The Crash check punishes these
        // immediately (kick, optional ip ban); a NaN/Infinity position must
        // never reach the position math.
        boolean bad = Crash.isInvalid(nx, ny, nz);

        m.positionChanged = hasPos;
        m.rotationChanged = hasRot;
        m.flagged = false;

        if (bad) {
            // Let Crash flag immediately (kick + optional ip ban), then pull
            // the player back so the bad position never reaches the server.
            Check crash = data.check("crash");
            if (crash != null && crash.isEnabled()) {
                crash.flagImmediate(data, "InvalidPos x=" + nx + " y=" + ny + " z=" + nz);
            }
            data.move().flagged = true;
            setback(data, null);
            return;
        }

        // Teleport / respawn: a giant jump in coordinates, or a pending server teleport.
        double dx = nx - m.lastX;
        double dy = ny - m.lastY;
        double dz = nz - m.lastZ;
        double horiz = Mth.horizontal(dx, dz);
        // Only a real teleport (setback after our own pull-back) resets the
        // pipeline. A fast cheat jump (dy > 3, "moved too quickly") must NOT
        // be treated as a teleport: it has to flow into the movement checks.
        if (m.teleporting) {
            resetAfterTeleport(data, nx, ny, nz);
            return;
        }

        // Store the packet position and the deltas.
        m.x = nx;
        m.y = ny;
        m.z = nz;
        m.dx = dx;
        m.dy = dy;
        m.dz = dz;
        m.lastHorizDelta = m.horizDelta;
        m.horizDelta = horiz;
        m.vertDelta = dy;
        m.lastOnGround = m.onGround;
        m.onGround = ground;
        if (ground) {
            m.groundTicks++;
            m.airTicks = 0;
            m.lastGroundY = ny;
        } else {
            m.airTicks++;
            m.groundTicks = 0;
        }
        m.moveTick++;
        m.packetsThisMoveTick++;
        m.lastHasFloorBelow = m.hasFloorBelow;

        // Environment counters (water, lava, web, climbable, slime, ice, soul sand).
        updateEnvironment(data);

        // Robust ground truth. Vanilla fly keeps onGround=true while rising; if
        // the client keeps moving up while claiming to stand, it is airborne
        // and the gravity simulation must keep running. A real jump (dy ~0.42)
        // is also treated as airborne so the launch tick flows into the sim.
        boolean claimedGround = m.onGround && m.hasFloorBelow;
        if (claimedGround && m.vertDelta > 0.05D) {
            m.risingGroundTicks++;
        } else {
            m.risingGroundTicks = 0;
        }
        m.lastRealGround = m.realGround;
        m.realGround = claimedGround && m.risingGroundTicks < 3 && Math.abs(m.vertDelta) <= 0.30D;

        // Vertical simulation: predict the next vertical velocity with vanilla gravity.
        simulateVertical(data);

        // Horizontal prediction: the maximum speed this move may have.
        m.predictedHoriz = predictedMaxHorizontal(data);
        m.lastSpeed = m.horizDelta;

        // Run the movement checks.
        runChecks(data);

        // Velocity decay (knockback).
        if (m.velocityTicks > 0) {
            m.velocityTicks--;
            m.velocityLen *= 0.91D;
            if (m.velocityTicks == 0) {
                m.velocityLen = 0;
                m.kbX = m.kbZ = m.kbY = 0;
            }
        }

        // A move that no check flagged is a valid position: remember it for setbacks.
        if (!m.flagged && !m.teleporting) {
            m.lastValid = new Location(p.getWorld(), nx, ny, nz, p.getLocation().getYaw(), p.getLocation().getPitch());
        }
    }

    private void simulateVertical(PlayerData data) {
        PlayerData.MoveData m = data.move();
        // "Real ground" is the robust flag: onGround AND an actual floor below
        // AND not a sustained rise while claiming to stand (vanilla fly spoofs
        // onGround=true while airborne). The gravity simulation keeps running
        // against the spoof so a climb cannot reset it.
        boolean realGround = m.realGround;
        boolean wasRealGround = m.lastRealGround;
        if (realGround) {
            m.simMotionY = 0;
            m.simAirTicks = 0;
            m.predictedVert = 0;
            return;
        }
        if (wasRealGround) {
            // Left the ground this move. This is a PURE PHYSICS prediction, never
            // calibrated from the observed rise (calibrating would let a cheat
            // set its own baseline on the first air tick and slip away). A rise
            // of 0.3+ is a vanilla jump (0.42), anything less is walking off an
            // edge (no upward velocity). Gravity takes over from there.
            m.simAirTicks = 1;
            m.simMotionY = m.vertDelta > 0.30D ? Physics.jump() : 0.0D;
            m.predictedVert = m.simMotionY;
            return;
        }
        m.simAirTicks++;
        // predictedVert = the velocity this tick's vertical move should have had.
        m.predictedVert = m.simMotionY;
        m.simMotionY = (m.simMotionY - Physics.gravity()) * Physics.airDrag();
    }

    private double predictedMaxHorizontal(PlayerData data) {
        PlayerData.MoveData m = data.move();
        Player p = data.player();
        boolean sprint = data.action().sprinting || p.isSprinting();
        boolean ground = m.onGround;

        // Base speed (blocks per tick).
        double base = ground ? (sprint ? 0.2863D : 0.2158D) : (sprint ? 0.2863D : 0.2158D);
        // Sprint jump gives a short burst in the air.
        if (!ground && m.simAirTicks <= 3 && sprint) base = Math.max(base, 0.33D);

        // Potion factors.
        double speedAmp = net.nopp.ac.util.Potions.amplifier(p, org.bukkit.potion.PotionEffectType.SPEED);
        double slowAmp = net.nopp.ac.util.Potions.amplifier(p, org.bukkit.potion.PotionEffectType.SLOW);
        if (speedAmp >= 0) base *= 1.0D + 0.2D * (speedAmp + 1);
        if (slowAmp >= 0) base *= Math.max(0.3D, 1.0D - 0.15D * (slowAmp + 1));

        // Environment factors.
        if (m.waterTicks > 0) base *= 0.5D;
        if (m.lavaTicks > 0) base *= 0.5D;
        if (m.webTicks > 0) base *= 0.33D;
        if (m.soulTicks > 0) base *= 0.4D;
        if (m.iceTicks > 0 && ground) base *= 1.9D;

        // Knockback adds to the allowed speed while it is active.
        double kbAllow = m.velocityLen;

        // Tolerance covers ping and server lag spikes. The ping part is capped
        // so a high-ping client cannot get an unlimited speed allowance.
        double tol = nopp.config().movementTolerance
                + nopp.config().pingTolerance * Math.min(data.connection().ping / 100.0D, 5.0D)
                + (ServerLagNow.lag() ? 0.05D : 0.0D);

        return base + kbAllow + tol;
    }

    private void updateEnvironment(PlayerData data) {
        PlayerData.MoveData m = data.move();
        Player p = data.player();
        // Use the client-declared position (m.x/y/z), not the server position:
        // behind Via a high-ping client's server position lags badly and would
        // misclassify the environment (water / climb / floor) and wrongly
        // exempt the checks. Never trigger a chunk load from the packet
        // (Netty) thread: if the chunk is not loaded yet, treat the
        // environment as unknown (no exemption, no floor).
        World world = p.getWorld();
        int fx = (int) Math.floor(m.x);
        int fy = (int) Math.floor(m.y);
        int fz = (int) Math.floor(m.z);
        if (!world.isChunkLoaded(fx >> 4, fz >> 4)) {
            m.waterTicks = m.lavaTicks = m.webTicks = m.climbTicks = 0;
            m.slimeTicks = m.iceTicks = m.soulTicks = 0;
            m.hasFloorBelow = false;
            return;
        }
        Block feet = world.getBlockAt(fx, fy, fz);
        Block below = world.getBlockAt(fx, fy - 1, fz);
        Material a = feet.getType();
        Material b = below.getType();

        if (Mat.isWater(a) || Mat.isWater(b)) m.waterTicks++; else m.waterTicks = 0;
        if (Mat.isLava(a) || Mat.isLava(b)) m.lavaTicks++; else m.lavaTicks = 0;
        if (Mat.isWeb(a) || Mat.isWeb(b)) m.webTicks++; else m.webTicks = 0;
        if (Mat.isClimbable(a) || Mat.isClimbable(b)) m.climbTicks++; else m.climbTicks = 0;
        if (Mat.isSlime(a) || Mat.isSlime(b)) m.slimeTicks++; else m.slimeTicks = 0;
        if (Mat.isIce(a) || Mat.isIce(b)) m.iceTicks++; else m.iceTicks = 0;
        if (Mat.isSoulSand(a) || Mat.isSoulSand(b)) m.soulTicks++; else m.soulTicks = 0;

        // Real floor check: a standable/stepable/liquid/web block below the feet.
        m.hasFloorBelow = Mat.isStandable(below) || Mat.isStepable(b)
                || Mat.isLiquid(b) || Mat.isWeb(b);
    }

    private void runChecks(PlayerData data) {
        for (Check check : data.checks().values()) {
            try {
                check.handleMove(data);
            } catch (Throwable ignored) {
                // A failing check must never break the pipeline.
            }
        }
    }

    /** Called by a check to pull the player back to the last valid position. */
    public void setback(PlayerData data, Check check) {
        Player p = data.player();
        PlayerData.MoveData m = data.move();
        if (p == null || m.lastValid == null || m.teleporting) return;
        if (!nopp.config().setback) return;
        if (check != null && !check.setbackEnabled()) return;

        Location target = m.lastValid.clone();
        m.teleporting = true;
        m.teleportTicks = nopp.config().teleportTicks;
        m.simMotionY = 0;
        m.simAirTicks = 0;
        m.kbX = m.kbZ = m.kbY = 0;
        m.velocityTicks = 0;
        m.velocityLen = 0;
        m.lastX = target.getX();
        m.lastY = target.getY();
        m.lastZ = target.getZ();
        p.teleport(target);
    }

    /** Called by the packet listener when the server sends a position (teleport) packet. */
    public void onServerTeleport(PlayerData data) {
        PlayerData.MoveData m = data.move();
        // A server position packet is usually a latency correction behind Via /
        // a proxy, not a real teleport. Only shorten the teleport window (2
        // ticks) instead of marking a full teleport, so high-ping clients do
        // not keep the movement checks exempt forever. Real teleports are
        // still caught by the large-delta reset in handleMove.
        m.teleportTicks = 2;
        m.velocityTicks = 0;
        m.velocityLen = 0;
    }

    /** Called by the packet listener when the server applies velocity (knockback) to this player. */
    public void applyVelocity(PlayerData data, double vx, double vy, double vz) {
        PlayerData.MoveData m = data.move();
        m.kbX = vx;
        m.kbY = vy;
        m.kbZ = vz;
        m.velocityLen = Mth.horizontal(vx, vz);
        m.velocityTicks = nopp.config().velocityTicks;
    }

    /** Reset the movement state after a teleport / respawn / big jump. */
    public void resetAfterTeleport(PlayerData data, double x, double y, double z) {
        Player p = data.player();
        PlayerData.MoveData m = data.move();
        if (p == null) return;
        m.lastX = x;
        m.lastY = y;
        m.lastZ = z;
        m.x = x;
        m.y = y;
        m.z = z;
        m.dx = m.dy = m.dz = 0;
        m.horizDelta = m.vertDelta = 0;
        m.simMotionY = 0;
        m.simAirTicks = 0;
        m.velocityTicks = 0;
        m.velocityLen = 0;
        m.kbX = m.kbZ = m.kbY = 0;
        // A large client-side move (the server rejecting a "moved too quickly"
        // position, or a fast cheat) must NOT exempt the checks: reset the
        // simulation and carry on. Only an active setback keeps the teleporting
        // flag, so a real server teleport still gets its grace ticks.
        m.lastValid = new Location(p.getWorld(), x, y, z, p.getLocation().getYaw(), p.getLocation().getPitch());
    }

    /** Called once per server tick to decay timers. */
    public void handleTick(PlayerData data) {
        PlayerData.MoveData m = data.move();
        m.packetsThisMoveTick = 0;
        if (m.teleportTicks > 0) {
            m.teleportTicks--;
            if (m.teleportTicks == 0) {
                m.teleporting = false;
                Player p = data.player();
                if (p != null) {
                    Location l = p.getLocation();
                    m.lastValid = l.clone();
                    m.lastX = l.getX();
                    m.lastY = l.getY();
                    m.lastZ = l.getZ();
                }
            }
        }
        if (m.iceTicks > 0) m.iceTicks--;
        if (m.waterTicks > 0) m.waterTicks--;
        if (m.lavaTicks > 0) m.lavaTicks--;
        if (m.webTicks > 0) m.webTicks--;
        if (m.slimeTicks > 0) m.slimeTicks--;
        if (m.soulTicks > 0) m.soulTicks--;
        if (m.climbTicks > 0) m.climbTicks--;
    }

    /** Server lag helper (avoid importing the manager in this hot path). */
    private static final class ServerLagNow {
        static boolean lag() {
            return net.nopp.ac.util.ServerLag.get().lagging(12.0D);
        }
    }
}
