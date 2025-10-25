package fr.mathis_bruel.endorah.decathlonGAHE.manager;

import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;

public class GameState {
    private Games game;
    private GameStatus status;
    private HashMap<Player, Float> participants;

    public GameState(Games game) {
        this.game = game;
        this.status = GameStatus.NOT_DISCOVERED;
        this.participants = new HashMap<>();
    }


    public Games getGame() {
        return game;
    }

    public void setGame(Games game) {
        this.game = game;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public HashMap<Player, Float> getParticipants() {
        return participants;
    }

    public void setParticipants(HashMap<Player, Float> participants) {
        this.participants = participants;
    }
}
