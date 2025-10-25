package fr.mathis_bruel.endorah.decathlonGAHE.commands;

import fr.mathis_bruel.endorah.decathlonGAHE.manager.Games;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class DecathlonTabCompleter implements TabCompleter {

    private static final List<String> MAIN_COMMANDS = Arrays.asList(
            "help",
            "join",
            "start",
            "stop",
            "status",
            "classement"
    );

    @Override
    @Nullable
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 0) {
            return MAIN_COMMANDS;
        }

        String subcommand = args[0].toLowerCase();

        switch (subcommand) {
            case "join":
                return handleJoinTabComplete(args);
            case "start":
                return handleStartTabComplete(args);
            case "stop":
                return handleStopTabComplete(args);
            case "classement":
                return handleClassementTabComplete(args);
            default:
                return new ArrayList<>();
        }
    }

    private List<String> handleJoinTabComplete(@NotNull String[] args) {
        if (args.length == 1) {
            // Afficher les jeux disponibles
            return Arrays.stream(Games.values())
                    .map(Games::getDisplayName)
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            // Afficher les arènes du jeu sélectionné
            String gameName = args[1];
            Games game = getGameByName(gameName);
            if (game != null) {
                return game.getArenes();
            }
            return new ArrayList<>();
        }

        if (args.length == 3) {
            // Afficher les noms des joueurs en ligne
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    private List<String> handleStartTabComplete(@NotNull String[] args) {
        if (args.length == 1) {
            // Afficher les jeux disponibles
            return Arrays.stream(Games.values())
                    .map(Games::getDisplayName)
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            // Afficher les arènes du jeu sélectionné
            String gameName = args[1];
            Games game = getGameByName(gameName);
            if (game != null) {
                return game.getArenes();
            }
            return new ArrayList<>();
        }

        return new ArrayList<>();
    }

    private List<String> handleStopTabComplete(@NotNull String[] args) {
        if (args.length == 1) {
            // Afficher les jeux disponibles
            return Arrays.stream(Games.values())
                    .map(Games::getDisplayName)
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            // Afficher les arènes du jeu sélectionné
            String gameName = args[1];
            Games game = getGameByName(gameName);
            if (game != null) {
                return game.getArenes();
            }
            return new ArrayList<>();
        }

        return new ArrayList<>();
    }

    private List<String> handleClassementTabComplete(@NotNull String[] args) {
        if (args.length == 1) {
            // Afficher les jeux disponibles (optionnel)
            List<String> completions = new ArrayList<>();
            completions.add("global");
            for (Games game : Games.values()) {
                completions.add(game.getDisplayName());
            }
            return completions;
        }

        return new ArrayList<>();
    }

    @Nullable
    private Games getGameByName(@NotNull String name) {
        for (Games game : Games.values()) {
            if (game.getDisplayName().equalsIgnoreCase(name)) {
                return game;
            }
        }
        return null;
    }
}

