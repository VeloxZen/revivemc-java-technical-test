package fr.revivemc;


import fr.revivemc.manager.EventsManager;
import fr.revivemc.manager.ScoreboardManager;
import fr.revivemc.task.ScoreboardUpdater;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {

    private static Main instance;
    private ScoreboardManager scoreboardManager;

    @Override
    public void onEnable() {
        this.instance = this;
        saveDefaultConfig();
        this.scoreboardManager = new ScoreboardManager(this);
        new EventsManager(this);

        for (Player p : Bukkit.getOnlinePlayers()) {
            scoreboardManager.createScoreboard(p);
        }

        ScoreboardUpdater scoreboardUpdater = new ScoreboardUpdater(this);

        // Utilisation d'une tache sync pour éviter les crash du au Thread-Safety (getHealth et getStatistics)
        scoreboardUpdater.runTaskTimer(this, 0, 40L);
    }

    @Override
    public void onDisable() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            scoreboardManager.removeScoreboard(p);
        }
    }


    public ScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }

    public static Main getInstance() {
        return instance;
    }
}
