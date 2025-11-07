package fr.mathis_bruel.endorah.decathlonGAHE.listeners;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import fr.mathis_bruel.endorah.decathlonGAHE.manager.Games;
import net.endorah.quake.api.PlayerRanking;
import net.endorah.quake.api.QuakeEndEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.HashMap;
import java.util.List;

public class QuakeListener implements Listener {

    @EventHandler
    public void onQuakeEnd(QuakeEndEvent event){

        HashMap<Player, String> classement = new HashMap<>();
        List<PlayerRanking> ranking = event.getPlayerRankings();

        for (int i = 0; i < ranking.size(); i++) {
            Player player = ranking.get(i).getPlayer();
            if (player != null && player.isOnline()) {
                int rank = ranking.get(i).getRank();
                String score = Main.getGamesManager().calculatePlayerScore(rank);
                classement.put(player, score);
            }
        }
        if (classement.isEmpty()) {
            org.bukkit.Bukkit.getLogger().warning("[DecathlonGAHE] Aucun joueur en ligne dans le classement");
            return;
        }

        Main.getInstance().getGamesManager().endGame(Games.QUAKE, classement);

    }

}
