package fr.mathis_bruel.endorah.decathlonGAHE.manager;


import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import fr.mathis_bruel.endorah.decathlonGAHE.listeners.*;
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
        this.listeners.add(new JumpListener());
        this.listeners.add(new DropperListener());
        this.listeners.add(new BlockPartyListener());
        this.listeners.add(new SpeedBuilderListener());
        this.listeners.add(new QuakeListener());
        this.listeners.add(new TntRunListener());
        this.listeners.add(new HideAndSeekListener());
        this.listeners.add(new SpeedMinerListener());
        this.listeners.add(new TntTagListener());


        this.listeners.forEach(listener -> Bukkit.getPluginManager().registerEvents(listener, main));
    }


}