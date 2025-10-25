package fr.mathis_bruel.endorah.decathlonGAHE.commands.handlers;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import fr.mathis_bruel.endorah.decathlonGAHE.manager.Games;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.stream.Collectors;

public class ClassementHandler {

    public static void handle(@NotNull CommandSender sender, @NotNull String[] args) {
        if (args.length < 2) {
            Map<String, Float> globalRanking = Main.getGamesManager().getGlobalRanking();
            
            sender.sendMessage(Main.getInstance().getPrefix() + "§aClassement global:");
            
            if (globalRanking.isEmpty()) {
                sender.sendMessage(Main.getInstance().getPrefix() + "§7Aucun classement disponible.");
                return;
            }
            
            var sortedRanking = globalRanking.entrySet().stream()
                    .sorted((e1, e2) -> Float.compare(e2.getValue(), e1.getValue()))
                    .limit(10)
                    .collect(Collectors.toList());
            
            int rank = 1;
            for (var entry : sortedRanking) {
                java.text.DecimalFormatSymbols symbols = new java.text.DecimalFormatSymbols();
                symbols.setDecimalSeparator(',');
                java.text.DecimalFormat df = new java.text.DecimalFormat("0.00", symbols);
                sender.sendMessage(Main.getInstance().getPrefix() + 
                    "§7" + rank + ". §b" + entry.getKey() + " §7- §a" + df.format(entry.getValue()) + " pts");
                rank++;
            }
        } else {
            String gameName = args[1];
            Games game = Games.getGame(gameName);
            
            if (game == null) {
                sender.sendMessage(Main.getInstance().getPrefix() + "§cLe jeu §b" + gameName + "§c n'existe pas.");
                return;
            }
            
            var classement = game.getClassement();
            
            sender.sendMessage(Main.getInstance().getPrefix() + "§aClassement du jeu §b" + gameName + "§a:");
            
            if (classement.isEmpty()) {
                sender.sendMessage(Main.getInstance().getPrefix() + "§7Aucun classement pour ce jeu.");
                return;
            }
            
            var sortedClassement = classement.entrySet().stream()
                    .sorted((e1, e2) -> {
                        float score1 = Float.parseFloat(e1.getValue().replace(",", "."));
                        float score2 = Float.parseFloat(e2.getValue().replace(",", "."));
                        return Float.compare(score2, score1);
                    })
                    .limit(10)
                    .collect(Collectors.toList());
            
            int rank = 1;
            for (var entry : sortedClassement) {
                sender.sendMessage(Main.getInstance().getPrefix() + 
                    "§7" + rank + ". §b" + entry.getKey().getName() + " §7- §a" + entry.getValue() + " pts");
                rank++;
            }
        }
    }
}

