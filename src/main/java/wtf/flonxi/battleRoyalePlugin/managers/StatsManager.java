package wtf.flonxi.battleRoyalePlugin.managers;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class StatsManager {

    private final Map<UUID, PlayerStats> stats = new HashMap<>();

    public PlayerStats getStats(UUID uuid) {
        return stats.computeIfAbsent(uuid, k -> new PlayerStats());
    }

    public void addKill(UUID uuid) {
        getStats(uuid).kills++;
    }

    public void addDeath(UUID uuid) {
        getStats(uuid).deaths++;
        getStats(uuid).currentKillstreak = 0;
    }

    public void addWin(UUID uuid) {
        getStats(uuid).wins++;
    }

    public void addKillstreak(UUID uuid) {
        PlayerStats s = getStats(uuid);
        s.currentKillstreak++;
        if (s.currentKillstreak > s.bestKillstreak) {
            s.bestKillstreak = s.currentKillstreak;
        }
    }

    public void reset(UUID uuid) {
        stats.remove(uuid);
    }

    public void resetAll() {
        for (PlayerStats s : stats.values()) {
            s.currentKillstreak = 0;
        }
    }

    public static class PlayerStats {
        public int kills = 0;
        public int deaths = 0;
        public int wins = 0;
        public int currentKillstreak = 0;
        public int bestKillstreak = 0;
    }
}
