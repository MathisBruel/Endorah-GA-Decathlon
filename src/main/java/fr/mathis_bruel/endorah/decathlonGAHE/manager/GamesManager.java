package fr.mathis_bruel.endorah.decathlonGAHE.manager;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import org.bukkit.entity.Player;

import java.util.HashMap;

public class GamesManager {

    public GamesManager() {

    }

    public void startGame(Games game, String arene) {
        game.getStartHandler().accept(arene);
        Main.getInstance().getWebManager().setGameInProgress(1, game.getDisplayName());
    }

    public void endGame(Games game, HashMap<Player, Float> classment) {
        // TODO: Implémenter la fin d'un jeu (avec classement)
    }



}
