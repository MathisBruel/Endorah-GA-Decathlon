package fr.mathis_bruel.endorah.decathlonGAHE.events;

import fr.mathis_bruel.endorah.decathlonGAHE.manager.Games;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Event déclenché quand un jeu se termine.
 */
public class GameEndEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Games game;

    public GameEndEvent(Games game) {
        super();
        this.game = game;
    }

    /**
     * Jeu concerné par l'event.
     */
    public Games getGame() {
        return game;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
