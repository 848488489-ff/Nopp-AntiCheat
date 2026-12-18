package net.nopp.ac.util;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * Potion effect helpers. Types added after 1.8 are looked up by name so the
 * code compiles against the 1.8 API but still reads newer effects.
 */
public final class Potions {

    private Potions() {
    }

    /** Amplifier of a potion effect, -1 when absent. (1.8 has no getPotionEffect.) */
    public static int amplifier(Player player, PotionEffectType type) {
        if (type == null || player == null) return -1;
        for (PotionEffect e : player.getActivePotionEffects()) {
            if (type.equals(e.getType())) return e.getAmplifier();
        }
        return -1;
    }

    public static PotionEffectType byName(String name) {
        try {
            PotionEffectType t = PotionEffectType.getByName(name);
            return t;
        } catch (Throwable t) {
            return null;
        }
    }

    public static int amplifierByName(Player player, String name) {
        return amplifier(player, byName(name));
    }
}
