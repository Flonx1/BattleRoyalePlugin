package wtf.flonxi.battleRoyalePlugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import wtf.flonxi.battleRoyalePlugin.BattleRoyalePlugin;
import wtf.flonxi.battleRoyalePlugin.managers.StatsManager;

import java.util.Set;

public class BRCommand implements CommandExecutor {

    private final BattleRoyalePlugin plugin;

    public BRCommand(BattleRoyalePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(plugin.getConfigManager().getMessage("cmd-help"));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "start":
                if (!sender.hasPermission("br.admin")) {
                    sender.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
                    return true;
                }
                plugin.getGameManager().startGame();
                sender.sendMessage(plugin.getConfigManager().getMessage("cmd-start"));
                break;

            case "stop":
                if (!sender.hasPermission("br.admin")) {
                    sender.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
                    return true;
                }
                plugin.getGameManager().endGame(null);
                sender.sendMessage(plugin.getConfigManager().getMessage("cmd-stop"));
                break;

            case "stats":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(plugin.getConfigManager().getMessage("player-only"));
                    return true;
                }
                Player player = (Player) sender;
                StatsManager.PlayerStats stats = plugin.getStatsManager().getStats(player.getUniqueId());
                sender.sendMessage(plugin.getConfigManager().getMessage("stats-header"));
                sender.sendMessage(plugin.getConfigManager().getMessage("stats-kills").replace("%kills%", String.valueOf(stats.kills)));
                sender.sendMessage(plugin.getConfigManager().getMessage("stats-deaths").replace("%deaths%", String.valueOf(stats.deaths)));
                sender.sendMessage(plugin.getConfigManager().getMessage("stats-wins").replace("%wins%", String.valueOf(stats.wins)));
                sender.sendMessage(plugin.getConfigManager().getMessage("stats-streak").replace("%streak%", String.valueOf(stats.bestKillstreak)));
                double kd = stats.deaths > 0 ? (double) stats.kills / stats.deaths : stats.kills;
                sender.sendMessage(plugin.getConfigManager().getMessage("stats-kd").replace("%kd%", String.format("%.2f", kd)));
                break;

            case "achievements":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(plugin.getConfigManager().getMessage("player-only"));
                    return true;
                }
                Player p = (Player) sender;
                Set<String> achievements = plugin.getAchievementManager().getAchievements(p.getUniqueId());
                sender.sendMessage(plugin.getConfigManager().getMessage("achievements-header"));
                if (achievements.isEmpty()) {
                    sender.sendMessage(plugin.getConfigManager().getMessage("no-achievements"));
                } else {
                    for (String ach : achievements) {
                        sender.sendMessage("§a✓ " + plugin.getConfigManager().getMessage("achievement." + ach));
                    }
                }
                break;

            case "compass":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(plugin.getConfigManager().getMessage("player-only"));
                    return true;
                }
                Player pl = (Player) sender;
                plugin.getLootManager().giveCompass(pl);
                break;

            case "reload":
                if (!sender.hasPermission("br.admin")) {
                    sender.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
                    return true;
                }
                plugin.reloadConfig();
                plugin.getConfigManager().reload();
                sender.sendMessage(plugin.getConfigManager().getMessage("cmd-reload"));
                break;

            default:
                sender.sendMessage(plugin.getConfigManager().getMessage("cmd-help"));
                break;
        }

        return true;
    }
}
