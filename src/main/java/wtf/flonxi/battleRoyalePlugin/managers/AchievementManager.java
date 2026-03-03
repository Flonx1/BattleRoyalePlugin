package wtf.flonxi.battleRoyalePlugin.managers;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import wtf.flonxi.battleRoyalePlugin.BattleRoyalePlugin;

import java.util.*;

public class AchievementManager {

    private final BattleRoyalePlugin plugin;
    private final Map<UUID, Set<String>> unlockedAchievements = new HashMap<>();

    public AchievementManager(BattleRoyalePlugin plugin) {
        this.plugin = plugin;
    }

    public void unlock(UUID uuid, String achievement) {
        Set<String> unlocked = unlockedAchievements.computeIfAbsent(uuid, k -> new HashSet<>());
        if (!unlocked.contains(achievement)) {
            unlocked.add(achievement);
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                player.sendMessage(plugin.getConfigManager().getMessage("achievement-unlock")
                        .replace("%achievement%", plugin.getConfigManager().getMessage("achievement." + achievement)));
                int reward = plugin.getConfig().getInt("economy.achievement-reward", 50);
                plugin.getEconomyManager().addCoins(uuid, reward);
            }
        }
    }

    public boolean hasAchievement(UUID uuid, String achievement) {
        return unlockedAchievements.getOrDefault(uuid, new HashSet<>()).contains(achievement);
    }

    public Set<String> getAchievements(UUID uuid) {
        return new HashSet<>(unlockedAchievements.getOrDefault(uuid, new HashSet<>()));
    }

    public void checkAchievements(UUID uuid) {
        StatsManager.PlayerStats stats = plugin.getStatsManager().getStats(uuid);

        if (stats.kills >= 1 && !hasAchievement(uuid, "first-blood")) {
            unlock(uuid, "first-blood");
        }
        if (stats.kills >= 10 && !hasAchievement(uuid, "killer")) {
            unlock(uuid, "killer");
        }
        if (stats.kills >= 50 && !hasAchievement(uuid, "assassin")) {
            unlock(uuid, "assassin");
        }
        if (stats.wins >= 1 && !hasAchievement(uuid, "winner")) {
            unlock(uuid, "winner");
        }
        if (stats.wins >= 10 && !hasAchievement(uuid, "champion")) {
            unlock(uuid, "champion");
        }
        if (stats.bestKillstreak >= 5 && !hasAchievement(uuid, "rampage")) {
            unlock(uuid, "rampage");
        }
    }
}
