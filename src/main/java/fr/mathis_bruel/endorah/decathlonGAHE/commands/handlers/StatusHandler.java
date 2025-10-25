package fr.mathis_bruel.endorah.decathlonGAHE.commands.handlers;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

public class StatusHandler {

    public static void handle(@NotNull CommandSender sender) {
        int currentGame = Main.getGamesManager().getCurrentGameNumber();
        Map<Integer, fr.mathis_bruel.endorah.decathlonGAHE.manager.GamesManager.GameHistoryEntry> history = 
                Main.getGamesManager().getGameHistory();

        sender.sendMessage(Main.getInstance().getPrefix() + "§aStatut du décathlon:");
        sender.sendMessage(Main.getInstance().getPrefix() + "§7- Jeu actuel: §b" + currentGame + " / 10");
        sender.sendMessage(Main.getInstance().getPrefix() + "§7- Jeux joués: §b" + history.size() + " / 10");

        if (!history.isEmpty()) {
            sender.sendMessage(Main.getInstance().getPrefix() + "§7- Historique des jeux:");
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            
            for (Map.Entry<Integer, fr.mathis_bruel.endorah.decathlonGAHE.manager.GamesManager.GameHistoryEntry> entry : history.entrySet()) {
                fr.mathis_bruel.endorah.decathlonGAHE.manager.GamesManager.GameHistoryEntry gameEntry = entry.getValue();
                Date date = new Date(gameEntry.getTimestamp());
                
                sender.sendMessage(Main.getInstance().getPrefix() + 
                    "§7  • Jeu §b" + gameEntry.getGameNumber() + "§7: §b" + gameEntry.getGameName() + 
                    " §7- §a" + sdf.format(date));
            }
        }
    }
}

