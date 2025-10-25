package fr.mathis_bruel.endorah.decathlonGAHE.commands.handlers;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class ClassementHandler {

    public static void handle(@NotNull CommandSender sender, @NotNull String[] args) {
        // TODO: Implémenter la logique pour afficher le classement

        if (args.length < 2) {
            // Classement global
            sender.sendMessage(Main.getInstance().getPrefix() + "§aClassement global:");
        } else {
            // Classement d'un jeu spécifique
            String game = args[1];
            sender.sendMessage(Main.getInstance().getPrefix() + "§aClassement du jeu §b" + game + "§a:");
        }

        // TODO: Afficher les données du classement
    }
}

