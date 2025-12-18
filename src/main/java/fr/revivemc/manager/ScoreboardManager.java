package fr.revivemc.manager;

import fr.revivemc.Main;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.ChatColor;
import org.bukkit.Statistic;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


public class ScoreboardManager {
    private final Main plugin;
    // Création d'un scoreboard et d'un objectif "sidebar" via NMS
    private final Scoreboard dummyScoreboard = new Scoreboard();
    private final ScoreboardObjective objective = dummyScoreboard.registerObjective("sidebar", IScoreboardCriteria.b);

    // Cache pour stocker ce que chaque joueur voit (évite le clignotement et le lag réseau)
    private final Map<UUID, Map<Integer, String>> contentCache = new HashMap<>();

    public ScoreboardManager(Main plugin) {
        this.plugin = plugin;
    }


    // Initialise le scoreboard pour un joueur à sa connexion
    public void createScoreboard(Player player) {
        String title = color(plugin.getConfig().getString("scoreboard.title", "&eScoreboard"));
        objective.setDisplayName(title);

        sendPacket(player, new PacketPlayOutScoreboardObjective(objective, 0));
        sendPacket(player, new PacketPlayOutScoreboardDisplayObjective(1, objective));

        contentCache.put(player.getUniqueId(), new HashMap<>());
        update(player);
    }

    // Met à jour les lignes dynamiquement
    public void update(Player player) {
        UUID uuid = player.getUniqueId();
        if (!contentCache.containsKey(uuid)) return;

        List<String> lines = plugin.getConfig().getStringList("scoreboard.lines");
        Map<Integer, String> playerCache = contentCache.get(uuid);

        int scoreValue = lines.size();

        for (String rawLine : lines) {
            // Traduction des couleurs et des variables (%player%, %kills%, etc.)
            String coloredLine = color(rawLine);
            String formattedLine = coloredLine
                    .replace("%player%", player.getName())
                    .replace("%kills%", String.valueOf(player.getStatistic(Statistic.PLAYER_KILLS)))
                    .replace("%health%", String.valueOf((int) player.getHealth()));


            String oldLine = playerCache.get(scoreValue);

            if (oldLine == null || !oldLine.equals(formattedLine)) {
                if (oldLine != null) {
                    removeScore(player, oldLine);
                }
                sendScore(player, formattedLine, scoreValue);
                playerCache.put(scoreValue, formattedLine);
            }
            scoreValue--;
        }
    }

    // Supprime le scoreboard (utilisé à la déconnexion)
    public void removeScoreboard(Player player) {

        sendPacket(player, new PacketPlayOutScoreboardObjective(objective, 1));
        contentCache.remove(player.getUniqueId());
    }

    // Envoie un score (une ligne) via paquet NMS
    private void sendScore(Player player, String line, int value) {
        ScoreboardScore score = new ScoreboardScore(dummyScoreboard, objective, line);
        score.setScore(value);
        sendPacket(player, new PacketPlayOutScoreboardScore(score));
    }

    // Supprime une ligne spécifique du scoreboard du joueur
    private void removeScore(Player player, String line) {
        sendPacket(player, new PacketPlayOutScoreboardScore(line));
    }

    // Utilitaire pour envoyer les paquets NMS au client
    private void sendPacket(Player player, Packet<?> packet) {
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}