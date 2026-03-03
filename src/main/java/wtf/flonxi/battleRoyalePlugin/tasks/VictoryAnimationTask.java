package wtf.flonxi.battleRoyalePlugin.tasks;

import org.bukkit.*;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import wtf.flonxi.battleRoyalePlugin.BattleRoyalePlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class VictoryAnimationTask extends BukkitRunnable {

    private final BattleRoyalePlugin plugin;
    private final List<UUID> winners;
    private final List<EnderDragon> dragons;
    private int ticks;
    private final int duration;

    public VictoryAnimationTask(BattleRoyalePlugin plugin, List<UUID> winners) {
        this.plugin = plugin;
        this.winners = winners;
        this.dragons = new ArrayList<>();
        this.ticks = 0;
        this.duration = plugin.getConfig().getInt("victory.animation-duration", 200);
    }

    public void start() {
        World world = plugin.getGameManager().getGameWorld();
        if (world == null) return;

        for (UUID uuid : winners) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) continue;

            Location spawnLoc = player.getLocation().add(0, 5, 0);
            EnderDragon dragon = (EnderDragon) world.spawnEntity(spawnLoc, EntityType.ENDER_DRAGON);
            
            dragon.setAI(false);
            dragon.setInvulnerable(true);
            dragon.setSilent(false);
            dragon.setCustomName(ChatColor.GOLD + "Victory Dragon");
            dragon.setCustomNameVisible(false);
            dragon.setPhase(EnderDragon.Phase.CIRCLING);
            
            dragon.addPassenger(player);
            dragons.add(dragon);

            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, duration, 255, false, false));
            player.setGameMode(GameMode.SPECTATOR);
            
            world.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 2.0f, 1.0f);
        }

        runTaskTimer(plugin, 0L, 1L);
    }

    @Override
    public void run() {
        if (ticks >= duration) {
            cleanup();
            cancel();
            return;
        }

        World world = plugin.getGameManager().getGameWorld();
        if (world == null) {
            cleanup();
            cancel();
            return;
        }

        double dragonSpeed = plugin.getConfig().getDouble("victory.dragon-speed", 0.5);
        double baseRadius = plugin.getConfig().getDouble("victory.circle-radius", 30.0);
        double baseHeight = plugin.getConfig().getDouble("victory.flight-height", 100.0);
        boolean particlesEnabled = plugin.getConfig().getBoolean("victory.particles-enabled", true);
        boolean soundsEnabled = plugin.getConfig().getBoolean("victory.sounds-enabled", true);

        for (int i = 0; i < dragons.size(); i++) {
            EnderDragon dragon = dragons.get(i);
            if (!dragon.isValid()) continue;

            if (i >= winners.size()) continue;
            
            Player player = Bukkit.getPlayer(winners.get(i));
            if (player == null || !player.isOnline()) continue;

            double angle = (ticks * 0.05) + (i * (Math.PI * 2 / dragons.size()));
            double radius = baseRadius + Math.sin(ticks * 0.02) * 10;
            double height = baseHeight + Math.sin(ticks * 0.03) * 20;

            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            
            Location targetLoc = new Location(world, x, height, z);
            
            Vector direction = targetLoc.toVector().subtract(dragon.getLocation().toVector()).normalize();
            dragon.setVelocity(direction.multiply(dragonSpeed));

            if (particlesEnabled) {
                if (ticks % 20 == 0) {
                    world.spawnParticle(Particle.DRAGON_BREATH, dragon.getLocation(), 50, 2, 2, 2, 0.1);
                    world.spawnParticle(Particle.END_ROD, dragon.getLocation(), 20, 1, 1, 1, 0.05);
                }

                if (ticks % 10 == 0) {
                    world.spawnParticle(Particle.FIREWORK, dragon.getLocation(), 10, 1, 1, 1, 0.1);
                }
            }

            if (soundsEnabled && ticks % 40 == 0) {
                world.playSound(dragon.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 1.0f, 1.0f);
            }

            player.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR, 
                new net.md_5.bungee.api.chat.TextComponent(
                    ChatColor.GOLD + "✦ " + ChatColor.YELLOW + "VICTORY FLIGHT" + 
                    ChatColor.GOLD + " ✦"));
        }

        if (soundsEnabled && ticks % 60 == 0) {
            for (Player online : Bukkit.getOnlinePlayers()) {
                online.playSound(online.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.5f, 1.0f);
            }
        }

        ticks++;
    }

    private void cleanup() {
        for (EnderDragon dragon : dragons) {
            if (dragon.isValid()) {
                dragon.getPassengers().forEach(dragon::removePassenger);
                dragon.remove();
            }
        }
        dragons.clear();
    }
}
