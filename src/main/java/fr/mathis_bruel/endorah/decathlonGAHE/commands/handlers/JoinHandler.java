package fr.mathis_bruel.endorah.decathlonGAHE.commands.handlers;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import fr.mathis_bruel.endorah.decathlonGAHE.manager.Games;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class JoinHandler {

    public static void handle(@NotNull CommandSender sender, @NotNull String[] args) {
        if (args.length < 3) {
            sender.sendMessage(Main.getInstance().getPrefix() + "§cUtilisation: /decathlon join <jeu> <arène> [player]");
            return;
        }

        String game = args[1];
        String arena = args[2];
        Player targetPlayer = null;

        Games gameEnum = Games.getGame(game);
        if (gameEnum == null) {
            sender.sendMessage(Main.getInstance().getPrefix() + "§cLe jeu §b" + game + "§c n'existe pas.");
            return;
        }

        if (!gameEnum.getArenaExistsHandler().apply(arena)) {
            sender.sendMessage(Main.getInstance().getPrefix() + "§cL'arène §b" + arena + "§c n'existe pas pour le jeu §b" + game + "§c.");
            return;
        }

        if (args.length > 3) {
            targetPlayer = Bukkit.getPlayer(args[3]);
            if (targetPlayer == null) {
                sender.sendMessage(Main.getInstance().getPrefix() + "§cLe joueur §b" + args[3] + "§c n'a pas été trouvé.");
                return;
            }
        }

        if (targetPlayer != null) {
            gameEnum.getJoinHandler().accept(targetPlayer, arena);
            sender.sendMessage(Main.getInstance().getPrefix() + "§aLe joueur §b" + targetPlayer.getName() + "§a a rejoint l'arène §b" + arena + "§a du jeu §b" + game + "§a.");
            return;
        }

        java.util.List<Player> players = new java.util.ArrayList<>(Bukkit.getOnlinePlayers());
        players.removeIf(player -> player.hasPermission("decathlon.bypass"));
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            long delayTicks = 4L * i;
            Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> gameEnum.getJoinHandler().accept(player, arena), delayTicks);
        }
        sender.sendMessage(Main.getInstance().getPrefix() + "§aLes joueurs ont rejoint l'arène §b" + arena + "§a du jeu §b" + game + "§a.");
    }
}

