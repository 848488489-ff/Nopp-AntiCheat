package net.nopp.ac.data;

import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckRegistry;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Per-player state: the processors' data plus the live check instances.
 */
public final class PlayerData {

    private final UUID uuid;
    private Player player;
    private final MoveData move = new MoveData();
    private final RotationData rotation = new RotationData();
    private final CombatData combat = new CombatData();
    private final ActionData action = new ActionData();
    private final ConnectionData connection = new ConnectionData();
    private final Map<String, Check> checks = new HashMap<String, Check>();

    private int ticks;
    private long joinMillis;
    /**
     * Whether this player is scanned at all. Default false (the anticheat is disabled): only a player who chose the
     * nopp mode (OpenHypixel /anticheat nopp) is tracked, so nobody is scanned unless they opt in.
     */
    public volatile boolean scanned;
    /** Client protocol version (from PacketEvents; behind Via this may report the server version). */
    private ClientVersion clientVersion;

    public PlayerData(Player player) {
        this.uuid = player.getUniqueId();
        this.player = player;
        this.joinMillis = System.currentTimeMillis();
        Location loc = player.getLocation();
        move.lastX = loc.getX();
        move.lastY = loc.getY();
        move.lastZ = loc.getZ();
        move.lastValid = loc.clone();
        move.onGround = player.isOnGround();
        move.lastOnGround = move.onGround;
        move.lastGroundY = loc.getY();
        rotation.lastYaw = loc.getYaw();
        rotation.lastPitch = loc.getPitch();
        rotation.yaw = loc.getYaw();
        rotation.pitch = loc.getPitch();
        // Every PlayerData carries its own live check instances from the moment
        // it is created (join or first packet), so the checks never depend on
        // the PlayerJoinEvent timing.
        for (Check check : CheckRegistry.create()) checks.put(check.key(), check);
    }

    public void tick() {
        ticks++;
    }

    public int ticks() {
        return ticks;
    }

    public UUID uuid() {
        return uuid;
    }

    public Player player() {
        Player p = player;
        if (p == null) p = Bukkit.getPlayer(uuid);
        return p;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public boolean online() {
        return player() != null;
    }

    public long joinMillis() {
        return joinMillis;
    }

    public ClientVersion clientVersion() {
        return clientVersion;
    }

    public void setClientVersion(ClientVersion clientVersion) {
        this.clientVersion = clientVersion;
    }

    public MoveData move() {
        return move;
    }

    public RotationData rotation() {
        return rotation;
    }

    public CombatData combat() {
        return combat;
    }

    public ActionData action() {
        return action;
    }

    public ConnectionData connection() {
        return connection;
    }

    public Map<String, Check> checks() {
        return checks;
    }

    public Check check(String key) {
        return checks.get(key);
    }

    /** Movement data: last position, deltas, ground state, simulation and setback tracking. */
    public static final class MoveData {
        public double lastX, lastY, lastZ;
        public double x, y, z;
        public double dx, dy, dz;
        public double horizDelta, vertDelta;
        public double lastHorizDelta;
        public boolean onGround, lastOnGround;
        public boolean positionChanged, rotationChanged;
        public int groundTicks, airTicks;
        public int moveTick;
        public int packetsThisMoveTick;
        public double lastGroundY;
        public Location lastValid;
        public double lastValidYaw, lastValidPitch;
        public boolean teleporting;
        public int teleportTicks;
        public boolean flagged;
        public boolean wasFlagged;
        public int lastFlagTick;
        // server-applied knockback / velocity
        public double kbX, kbZ, kbY;
        public int velocityTicks;
        public double velocityLen;
        // vertical simulation
        public double simMotionY;
        public double predictedVert;
        public int simAirTicks;
        public double maxRiseThisJump;
        public double maxFallThisAir;
        // horizontal prediction
        public double predictedHoriz;
        public int hoverTicks;
        public int strafeTicks;
        public double windowDist;
        public int windowTicks;
        public double lastSpeed;
        // net-displacement window (start point + tick count). A net displacement
        // is robust against packet reordering (jitter cancels out) while a
        // sustained cheat direction accumulates, so checks use this instead of
        // per-packet deltas under high latency.
        public double winX, winY, winZ;
        public int winTicks;
        public double airNetVert;
        // environment counters (updated by the movement processor each move)
        public int waterTicks, lavaTicks, webTicks, climbTicks, slimeTicks, iceTicks, soulTicks;
        // whether there is a real floor directly below the feet (false when the
        // client spoofs onGround while actually airborne - vanilla fly)
        public boolean hasFloorBelow;
        public boolean lastHasFloorBelow;
        // Robust "really on the ground" flag. Vanilla fly spoofs onGround=true
        // while airborne; a client that keeps rising while claiming to stand is
        // not on the ground. risingGroundTicks counts those contradictions so
        // the gravity simulation keeps running against the spoof.
        public boolean realGround;
        public boolean lastRealGround;
        public int risingGroundTicks;
        // flight-extra state (AirSpeed / VerticalMotion / Bhop)
        public int airSpeedTicks;
        public double airSpeedDist;
        public double airSpeedStartX, airSpeedStartZ, airSpeedStartY;
        public double airSpeedMinY, airSpeedMaxY;
        public int riseTicks;
        public double riseHeight;
        public int bhopCount;
    }

    /** Rotation data: deltas and aim statistics. */
    public static final class RotationData {
        public double yaw, pitch;
        public double lastYaw, lastPitch;
        public double deltaYaw, deltaPitch;
        public double lastDeltaYaw, lastDeltaPitch;
        public double gcdYaw, gcdPitch;
        public int rotationTicks;
        public double totalYaw, totalPitch;
        public int samples;
    }

    /** Combat data: attacks, swings and target tracking. */
    public static final class CombatData {
        public int lastAttackTick;
        public int attackTicks;
        public int hitTicks;
        public int targetEntityId = -1;
        public double targetX, targetY, targetZ;
        public double lastTargetX, lastTargetY, lastTargetZ;
        public int attacksThisSecond;
        public int secondStartTick;
        public int targetCount;
        public int lastTargetSwitchTick;
        public double cps;
        public final long[] swings = new long[64];
        public int swingIndex;
        public int swingsThisSecond;
        public int secondSwingStartTick;
    }

    /** Action data: entity actions, interactions and block actions. */
    public static final class ActionData {
        public boolean sprinting, sneaking;
        public boolean usingItem;
        public boolean inventoryOpen;
        public boolean riding;
        public int lastPlaceTick;
        public int lastBreakTick;
        public int lastDigStartTick;
        public int lastInteractTick;
        public int lastAnimationTick;
        public int placeCount;
        public int placeWindowStartTick;
        public double lastPlaceX, lastPlaceY, lastPlaceZ;
    }

    /** Connection data: ping estimate, packet timing. */
    public static final class ConnectionData {
        public long lastKeepAliveNanos;
        public int keepAliveTicks;
        public double ping;
        public int packetsThisSecond;
        public int secondStartTick;
        public int maxPacketsThisSecond;
    }
}
