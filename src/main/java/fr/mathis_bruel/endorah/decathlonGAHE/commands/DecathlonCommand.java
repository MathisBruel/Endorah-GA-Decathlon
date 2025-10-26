package fr.mathis_bruel.endorah.decathlonGAHE.commands;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import fr.mathis_bruel.endorah.decathlonGAHE.commands.handlers.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class DecathlonCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        if (strings.length == 0) {
            HelpHandler.handle(commandSender);
            return true;
        }

        String subcommand = strings[0].toLowerCase();

        switch (subcommand) {
            case "help":
                HelpHandler.handle(commandSender);
                break;
            case "join":
                JoinHandler.handle(commandSender, strings);
                break;
            case "start":
                StartHandler.handle(commandSender, strings);
                break;
            case "stop":
                StopHandler.handle(commandSender, strings);
                break;
            case "status":
                StatusHandler.handle(commandSender);
                break;
            case "classement":
                ClassementHandler.handle(commandSender, strings);
                break;
            case "reload":
                // Permission check: demande la permission 'decathlon.reload' ou op
                if (!commandSender.hasPermission("decathlon.reload") && !commandSender.isOp()) {
                    commandSender.sendMessage(Main.getInstance().getPrefix() + "§cVous n'avez pas la permission d'exécuter cette commande.");
                    break;
                }

                // Reload config
                Main.getInstance().reloadConfig();

                // Recharger les données du GamesManager (qui mettra aussi à jour le WebManager via loadGameStates)
                if (Main.getGamesManager() != null) {
                    Main.getGamesManager().loadDecathlonData();
                }

                // Demander au WebManager de recharger les fichiers et redémarrer le serveur web
                if (Main.getInstance().getWebManager() != null) {
                    Main.getInstance().getWebManager().reload();
                }

                commandSender.sendMessage(Main.getInstance().getPrefix() + "§aConfiguration rechargée et site web mis à jour.");
                break;
            default:
                commandSender.sendMessage(Main.getInstance().getPrefix() + "§cSous-commande inconnue. Tapez §b/decathlon help§c pour l'aide.");
                break;
        }

        return true;
    }
}
