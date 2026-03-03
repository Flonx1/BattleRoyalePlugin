package wtf.flonxi.battleRoyalePlugin.managers;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.scheduler.BukkitRunnable;
import wtf.flonxi.battleRoyalePlugin.BattleRoyalePlugin;

import java.util.Random;

public class LootManager {

    private final BattleRoyalePlugin plugin;
    private final Random random = new Random();

    public LootManager(BattleRoyalePlugin plugin) {
        this.plugin = plugin;
    }

    public void spawnAirdrop() {
        World world = plugin.getGameManager().getGameWorld();
        if (world == null) return;

        int range = plugin.getConfig().getInt("world.arena-size") / 2 - 20;
        int x = random.nextInt(range * 2) - range;
        int z = random.nextInt(range * 2) - range;

        int groundY = world.getHighestBlockYAt(x, z);
        Location chestLoc = new Location(world, x, groundY + 1, z);
        
        Block block = chestLoc.getBlock();
        block.setType(Material.CHEST);
        if (block.getState() instanceof Chest) {
            Chest chest = (Chest) block.getState();
            fillAirdropChest(chest);
        }
        
        world.spawnParticle(Particle.EXPLOSION_EMITTER, chestLoc.clone().add(0, 1, 0), 3);
        world.playSound(chestLoc, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
        
        new BukkitRunnable() {
            private int ticks = 0;
            @Override
            public void run() {
                if (ticks >= 100 || !block.getType().equals(Material.CHEST)) {
                    cancel();
                    return;
                }
                world.spawnParticle(Particle.FLAME, chestLoc.clone().add(0, 1, 0), 2);
                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void fillAirdropChest(Chest chest) {
        Random rand = new Random();
        
        chest.getInventory().clear();
        
        chest.getInventory().setItem(rand.nextInt(27), new ItemStack(Material.DIAMOND_SWORD));
        chest.getInventory().setItem(rand.nextInt(27), new ItemStack(Material.DIAMOND_CHESTPLATE));
        chest.getInventory().setItem(rand.nextInt(27), new ItemStack(Material.GOLDEN_APPLE, 5));
        chest.getInventory().setItem(rand.nextInt(27), new ItemStack(Material.BOW));
        chest.getInventory().setItem(rand.nextInt(27), new ItemStack(Material.ARROW, 32));
    }

    public void giveCompass(Player player) {
        if (plugin.getGameManager().getGameWorld() == null || !player.getWorld().equals(plugin.getGameManager().getGameWorld())) {
            player.sendMessage(plugin.getConfigManager().getMessage("compass-wrong-world"));
            return;
        }

        Player nearest = findNearestPlayer(player);
        if (nearest == null) {
            player.sendMessage(plugin.getConfigManager().getMessage("compass-no-players"));
            return;
        }

        ItemStack compass = new ItemStack(Material.COMPASS);
        CompassMeta meta = (CompassMeta) compass.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.GOLD + "Player Tracker");
            meta.setLodestoneTracked(false);
            meta.setLodestone(nearest.getLocation());
            compass.setItemMeta(meta);
        }

        player.getInventory().addItem(compass);
        player.sendMessage(plugin.getConfigManager().getMessage("compass-given")
                .replace("%player%", nearest.getName())
                .replace("%distance%", String.valueOf((int) player.getLocation().distance(nearest.getLocation()))));
    }

    private Player findNearestPlayer(Player player) {
        Player nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.equals(player) || p.getGameMode() != GameMode.SURVIVAL) continue;
            if (!p.getWorld().equals(player.getWorld())) continue;

            String team1 = plugin.getTeamManager().getPlayerTeam(player.getUniqueId());
            String team2 = plugin.getTeamManager().getPlayerTeam(p.getUniqueId());
            if (team1 != null && team1.equals(team2)) continue;

            double distance = player.getLocation().distance(p.getLocation());
            if (distance < minDistance) {
                minDistance = distance;
                nearest = p;
            }
        }

        return nearest;
    }
}
