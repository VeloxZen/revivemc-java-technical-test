package fr.revivemc.task;

import fr.revivemc.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ScoreboardUpdater extends BukkitRunnable {

    private final Main main;

    public ScoreboardUpdater(Main main) {
        this.main = main;
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            main.getScoreboardManager().update(player);
        }
    }
}
