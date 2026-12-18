package net.nopp.ac.manager;

/**
 * Reasons a check is not allowed to flag. Checked live by ExemptManager.
 */
public enum ExemptType {
    BYPASS,          // nopp.bypass permission
    SERVER_LAG,      // server running below the TPS threshold
    PING,            // player ping above the threshold
    JOIN,            // recently joined
    TELEPORT,        // server teleport / respawn
    RESPAWN,
    VELOCITY,        // server-applied velocity (knockback) recently
    WATER,
    LAVA,
    WEB,
    CLIMBABLE,
    SLIME,
    SOUL_SAND,
    ICE,
    SNOW,
    RIDING,
    FLYING,          // creative flight
    CREATIVE,
    SPECTATOR,
    ELYTRA,
    SWIMMING,
    USING_ITEM,
    INVENTORY,
    BLOCKING
}
