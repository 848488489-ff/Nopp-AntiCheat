package net.nopp.ac.manager;

import net.nopp.ac.data.PlayerData;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Maps players to their PlayerData.
 */
public final class DataManager {

    private final Map<UUID, PlayerData> data = new HashMap<UUID, PlayerData>();

    public PlayerData get(Player player) {
        if (player == null) return null;
        PlayerData d = data.get(player.getUniqueId());
        if (d == null) {
            d = new PlayerData(player);
            data.put(player.getUniqueId(), d);
        }
        return d;
    }

    public PlayerData get(UUID uuid) {
        return uuid == null ? null : data.get(uuid);
    }

    public void remove(Player player) {
        if (player != null) data.remove(player.getUniqueId());
    }

    /** Turn scanning on/off for one player (the OpenHypixel /anticheat nopp mode drives this). */
    public void setScanned(Player player, boolean scanned) {
        if (player == null) return;
        PlayerData d = get(player);
        if (d != null) d.scanned = scanned;
    }

    public Collection<PlayerData> all() {
        return data.values();
    }

    public int size() {
        return data.size();
    }
}
