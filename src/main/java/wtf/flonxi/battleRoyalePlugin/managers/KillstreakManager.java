package wtf.flonxi.battleRoyalePlugin.managers;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import wtf.flonxi.battleRoyalePlugin.BattleRoyalePlugin;

import java.util.UUID;

public class KillstreakManager {

    private final BattleRoyalePlugin plugin;

    public KillstreakManager(BattleRoyalePlugin plugin) {
        this.plugin = plugin;
    }

    public void checkKillstreak(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) return;

        int streak = plugin.getStatsManager().getStats(uuid).currentKillstreak;

        switch (streak) {
            case 3:
                player.sendMessage(plugin.getConfigManager().getMessage("killstreak-3"));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 200, 0));
                Bukkit.broadcastMessage(plugin.getConfigManager().getMessage("killstreak-broadcast")
                        .replace("%player%", player.getName())
                        .replace("%streak%", "3"));
                break;
            case 5:
                player.sendMessage(plugin.getConfigManager().getMessage("killstreak-5"));
                player.getInventory().addItem(new ItemStack(Material.GOLDEN_APPLE, 3));
                player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 100, 1));
                Bukkit.broadcastMessage(plugin.getConfigManager().getMessage("killstreak-broadcast")
                        .replace("%player%", player.getName())
                        .replace("%streak%", "5"));
                break;
            case 7:
                player.sendMessage(plugin.getConfigManager().getMessage("killstreak-7"));
                player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 300, 0));
                player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 300, 0));
                Bukkit.broadcastMessage(plugin.getConfigManager().getMessage("killstreak-broadcast")
                        .replace("%player%", player.getName())
                        .replace("%streak%", "7"));
                break;
            case 10:
                player.sendMessage(plugin.getConfigManager().getMessage("killstreak-10"));
                player.getInventory().addItem(new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 600, 1));
                Bukkit.broadcastMessage(plugin.getConfigManager().getMessage("killstreak-broadcast")
                        .replace("%player%", player.getName())
                        .replace("%streak%", "10"));
                plugin.getAchievementManager().unlock(uuid, "unstoppable");
                break;
        }
    }
}
