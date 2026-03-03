package wtf.flonxi.battleRoyalePlugin;

import org.bukkit.plugin.java.JavaPlugin;
import wtf.flonxi.battleRoyalePlugin.commands.BRCommand;
import wtf.flonxi.battleRoyalePlugin.listeners.GameListener;
import wtf.flonxi.battleRoyalePlugin.managers.*;
import wtf.flonxi.battleRoyalePlugin.tasks.ScoreboardTask;

import java.io.File;

public final class BattleRoyalePlugin extends JavaPlugin {

    private GameManager gameManager;
    private TeamManager teamManager;
    private EconomyManager economyManager;
    private ConfigManager configManager;
    private LootManager lootManager;
    private StatsManager statsManager;
    private KillstreakManager killstreakManager;
    private AchievementManager achievementManager;
    private KitManager kitManager;
    String version = "2.4";
    String lastUpdate = "06.01.2026";
    @Override
    public void onEnable() {
        getLogger().info("\nStarting BattleRoyalePlugin...\nCreator: Flonxi\nVersion: " + version + "\nLast update - " + lastUpdate);

        saveDefaultConfig();
        createLangFiles();
        
        this.configManager = new ConfigManager(this);
        this.economyManager = new EconomyManager();
        this.teamManager = new TeamManager(this);
        this.lootManager = new LootManager(this);
        this.statsManager = new StatsManager();
        this.killstreakManager = new KillstreakManager(this);
        this.achievementManager = new AchievementManager(this);
        this.kitManager = new KitManager(this);
        this.gameManager = new GameManager(this);

        gameManager.createNewGameWorld();

        getServer().getPluginManager().registerEvents(new GameListener(this), this);
        
        getCommand("br").setExecutor(new BRCommand(this));
        
        new ScoreboardTask(this).runTaskTimer(this, 0L, 20L);
        
        gameManager.setupLobby();
    }

    @Override
    public void onDisable() {
        if (gameManager != null) {
            gameManager.cleanup();
        }
    }

    private void createLangFiles() {
        File langDir = new File(getDataFolder(), "langs");
        if (!langDir.exists()) {
            langDir.mkdirs();
        }
        if (!new File(langDir, "en.yml").exists()) {
            saveResource("langs/en.yml", false);
        }
        if (!new File(langDir, "ru.yml").exists()) {
            saveResource("langs/ru.yml", false);
        }
        if (!new File(langDir, "de.yml").exists()) {
            saveResource("langs/de.yml", false);
        }
    }

    public GameManager getGameManager() {
        return gameManager;
    }

    public TeamManager getTeamManager() {
        return teamManager;
    }

    public EconomyManager getEconomyManager() {
        return economyManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public LootManager getLootManager() {
        return lootManager;
    }

    public StatsManager getStatsManager() {
        return statsManager;
    }

    public KillstreakManager getKillstreakManager() {
        return killstreakManager;
    }

    public AchievementManager getAchievementManager() {
        return achievementManager;
    }

    public KitManager getKitManager() {
        return kitManager;
    }
}