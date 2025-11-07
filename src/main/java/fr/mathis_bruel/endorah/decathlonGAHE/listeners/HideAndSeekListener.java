package fr.mathis_bruel.endorah.decathlonGAHE.listeners;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import fr.mathis_bruel.endorah.decathlonGAHE.manager.Games;
import fr.mathis_bruel.endorah.jump.event.GameEndEvent;
import fr.mathis_bruel.endorah.jump.model.PlayerData;
import net.endorah.HideAndSeek.api.HASGameHiderRankingEndEvent;
import net.endorah.HideAndSeek.core.HiderData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class HideAndSeekListener implements Listener {

    @EventHandler
    public void onJumpEnd(HASGameHiderRankingEndEvent event) {
        HashMap<Player, String> classement = new HashMap<>();
        List<HiderData> ranking = event.getRanking();

        for (int i = 0; i < ranking.size(); i++) {
            Player player =  ranking.get(i).getPlayer();
            if (player != null && player.isOnline()) {
                int rank = ranking.get(i).getRank();
                String score = Main.getGamesManager().calculatePlayerScore(rank);
                classement.put(player, score);
            }
        }

        if (classement.isEmpty()) {
            Bukkit.getLogger().warning("[DecathlonGAHE] Aucun joueur en ligne dans le classement");
            return;
        }

        Main.getInstance().getGamesManager().endGame(Games.HIDEANDSEEK, classement);
    }

}
