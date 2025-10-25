package fr.mathis_bruel.endorah.decathlonGAHE.commands.handlers;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class HelpHandler {

    public static void handle(@NotNull CommandSender sender) {
        String help = Main.getInstance().getPrefix() + "§7Utilisation du plugin §bDecathlon§7:\n" +
                "§b/decathlon help §7- Affiche cette aide.\n" +
                "§b/decathlon join <jeu> <arène> [player] §7- Faire rejoindre tous les joueurs à une arène d'un jeu.\n" +
                "§b/decathlon start <jeu> <arène> §7- Démarre une arène d'un jeu.\n" +
                "§b/decathlon stop <jeu> <arène> §7- Stoppe une arène d'un jeu.\n" +
                "§b/decathlon status §7- Affiche le statut du décathlon.\n" +
                "§b/decathlon classement [jeu] §7- Affiche le classement global ou d'un jeu.";

        sender.sendMessage(help);
    }
}

