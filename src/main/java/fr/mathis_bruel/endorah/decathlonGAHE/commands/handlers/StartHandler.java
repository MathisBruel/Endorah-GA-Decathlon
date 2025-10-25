package fr.mathis_bruel.endorah.decathlonGAHE.commands.handlers;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import fr.mathis_bruel.endorah.decathlonGAHE.manager.Games;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class StartHandler {

    public static void handle(@NotNull CommandSender sender, @NotNull String[] args) {
        if (args.length < 3) {
            sender.sendMessage(Main.getInstance().getPrefix() + "§cUtilisation: /decathlon start <jeu> <arène>");
            return;
        }

        String game = args[1];
        String arena = args[2];

        Games gameEnum = Games.getGame(game);
        if (gameEnum == null) {
            sender.sendMessage(Main.getInstance().getPrefix() + "§cLe jeu §b" + game + "§c n'existe pas.");
            return;
        }

        if (!gameEnum.getArenaExistsHandler().apply(arena)) {
            sender.sendMessage(Main.getInstance().getPrefix() + "§cL'arène §b" + arena + "§c n'existe pas pour le jeu §b" + game + "§c.");
            return;
        }

        Main.getGamesManager().startGame(gameEnum, arena);

        sender.sendMessage(Main.getInstance().getPrefix() + "§aL'arène §b" + arena + "§a du jeu §b" + game + "§a a été démarrée.");
    }
}

