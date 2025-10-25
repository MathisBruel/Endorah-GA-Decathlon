package fr.mathis_bruel.endorah.decathlonGAHE.listeners;


import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.List;

public final class ListenerManager {

    private final List<Listener> listeners = new ArrayList<>();

    private final Main main;

    public ListenerManager(Main main) {
        this.main = main;
    }

    public void registerListener() {
        this.listeners.add(new JumpGameListener());
        this.listeners.forEach(listener -> Bukkit.getPluginManager().registerEvents(listener, main));
    }


}