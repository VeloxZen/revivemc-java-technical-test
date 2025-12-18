package fr.revivemc.manager;

import fr.revivemc.Main;
import fr.revivemc.events.PlayerConnection;

public class EventsManager {

    public EventsManager(Main plugin) {
        plugin.getServer().getPluginManager().registerEvents(new PlayerConnection(), plugin);
    }
}
