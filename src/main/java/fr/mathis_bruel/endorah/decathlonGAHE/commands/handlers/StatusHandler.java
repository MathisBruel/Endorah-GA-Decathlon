package fr.mathis_bruel.endorah.decathlonGAHE.commands.handlers;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class StatusHandler {

    public static void handle(@NotNull CommandSender sender) {
        // TODO: Implémenter la logique pour afficher le statut du décathlon

        sender.sendMessage(Main.getInstance().getPrefix() + "§aStatut du décathlon:");
        sender.sendMessage(Main.getInstance().getPrefix() + "§7- Jeux en cours: §b0");
        sender.sendMessage(Main.getInstance().getPrefix() + "§7- Joueurs actifs: §b0");
    }
}

