package net.nopp.ac.util;

import org.bukkit.Material;
import org.bukkit.block.Block;

/**
 * Block / material classification. Newer materials (post 1.8) are resolved by
 * name so the same code compiles against the 1.8 API but still understands
 * them on newer servers.
 */
public final class Mat {

    private Mat() {
    }

    public static boolean isWater(Material m) {
        return m == Material.WATER || m == Material.STATIONARY_WATER;
    }

    public static boolean isLava(Material m) {
        return m == Material.LAVA || m == Material.STATIONARY_LAVA;
    }

    public static boolean isLiquid(Material m) {
        return isWater(m) || isLava(m);
    }

    public static boolean isClimbable(Material m) {
        return m == Material.LADDER || m == Material.VINE || m == byName("SCAFFOLDING");
    }

    public static boolean isWeb(Material m) {
        return m == Material.WEB;
    }

    public static boolean isIce(Material m) {
        return m == Material.ICE || m == Material.PACKED_ICE
                || m == byName("FROSTED_ICE") || m == byName("BLUE_ICE");
    }

    public static boolean isSlime(Material m) {
        return m == Material.SLIME_BLOCK;
    }

    public static boolean isSoulSand(Material m) {
        return m == Material.SOUL_SAND;
    }

    public static boolean isHoney(Material m) {
        return m == byName("HONEY_BLOCK");
    }

    public static boolean isPowderSnow(Material m) {
        return m == byName("POWDER_SNOW");
    }

    public static boolean isSnow(Material m) {
        return m == Material.SNOW || m == byName("SNOW_BLOCK");
    }

    public static boolean isCarpetLike(Material m) {
        return m.name().contains("CARPET") || m == Material.SNOW;
    }

    /** Blocks a player can "step" on without jumping (stairs, slabs, fences, walls, carpets...). */
    public static boolean isStepable(Material m) {
        String n = m.name();
        return n.contains("STAIRS") || n.contains("SLAB") || n.contains("STEP")
                || n.contains("FENCE") || n.contains("WALL") || n.contains("CARPET")
                || n.contains("PRESSURE") || n.contains("PLATE") || m == Material.SNOW
                || n.contains("RAIL") || n.contains("PATH") || m == Material.TRAP_DOOR
                || n.contains("TRAPDOOR") || n.contains("CANDLE") || n.contains("LILY")
                || n.contains("TORCH") || n.contains("BUTTON") || n.contains("LEVER")
                || n.contains("COBWEB") || m == Material.WEB;
    }

    public static boolean isFallingBlock(Material m) {
        return m == Material.SAND || m == Material.GRAVEL || m == Material.ANVIL
                || m == byName("CONCRETE_POWDER") || m == byName("SCAFFOLDING");
    }

    public static boolean isAir(Material m) {
        return m == Material.AIR || m == byName("CAVE_AIR") || m == byName("VOID_AIR");
    }

    public static boolean isSolid(Material m) {
        return m != null && m.isSolid();
    }

    public static Material byName(String name) {
        try {
            Material m = Material.matchMaterial(name);
            return m != null ? m : Material.AIR;
        } catch (Throwable t) {
            return Material.AIR;
        }
    }

    /** Whether the block at the given feet position is a solid floor to stand on. */
    public static boolean isStandable(Block block) {
        if (block == null) return false;
        Material m = block.getType();
        return m.isSolid() && !isLiquid(m);
    }
}
