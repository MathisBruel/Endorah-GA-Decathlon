package fr.mathis_bruel.endorah.decathlonGAHE.listeners;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import fr.mathis_bruel.endorah.decathlonGAHE.manager.Games;
import fr.mathisbruel.endorah.mfmblockparty.events.GameEndEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.HashMap;

public class BlockPartyListener implements Listener {

    @EventHandler
    public void onBlockPartyEnd(GameEndEvent event) {
        HashMap<Player, String> classement = new HashMap<>();
        for (int i = 0; i < event.getRanking().size(); i++) {
            Player player = event.getRanking().get(i).getPlayer();
            int rank = event.getRanking().get(i).getRank();
            String score = fr.mathis_bruel.endorah.decathlonGAHE.Main.getGamesManager().calculatePlayerScore(rank);
            classement.put(player, score);
        }


        if (classement.isEmpty()) {
            Bukkit.getLogger().warning("[DecathlonGAHE] Aucun joueur en ligne dans le classement");
            return;
        }

        Main.getInstance().getGamesManager().endGame(Games.BLOCKPARTY, classement);
    }

}
