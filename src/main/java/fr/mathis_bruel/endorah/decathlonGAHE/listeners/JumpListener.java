package fr.mathis_bruel.endorah.decathlonGAHE.listeners;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import fr.mathis_bruel.endorah.decathlonGAHE.manager.Games;
import fr.mathis_bruel.endorah.jump.event.GameEndEvent;
import fr.mathis_bruel.endorah.jump.model.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class JumpListener implements Listener {

    @EventHandler
    public void onJumpEnd(GameEndEvent event) {
        HashMap<Player, String> classement = new HashMap<>();
        List<PlayerData> ranking = event.getRanking();
        
        for (int i = 0; i < ranking.size(); i++) {
            UUID playerId = ranking.get(i).getPlayerId();
            Player player = Bukkit.getPlayer(playerId);
            if (player != null && player.isOnline()) {
                int rank = ranking.get(i).getRank();
                String score = Main.getGamesManager().calculatePlayerScore(i + 1);
                classement.put(player, score);
            }
        }

        if (classement.isEmpty()) {
            Bukkit.getLogger().warning("[DecathlonGAHE] Aucun joueur en ligne dans le classement");
            return;
        }

        Main.getInstance().getGamesManager().endGame(Games.JUMP, classement);
    }

}
