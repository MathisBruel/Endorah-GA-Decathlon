package fr.mathis_bruel.endorah.decathlonGAHE.commands;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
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
            "classement",
            "reload"
    );

    @Override
    @Nullable
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            // Filtrer les commandes selon les permissions
            List<String> availableCommands = new ArrayList<>();
            
            for (String cmd : MAIN_COMMANDS) {
                switch (cmd) {
                    case "help":
                    case "status":
                    case "classement":
                        availableCommands.add(cmd);
                        break;
                    case "join":
                        if (sender.hasPermission("decathlon.user") || sender.isOp()) {
                            availableCommands.add(cmd);
                        }
                        break;
                    case "start":
                    case "stop":
                    case "reload":
                        if (sender.hasPermission("decathlon.admin") || sender.isOp()) {
                            availableCommands.add(cmd);
                        }
                        break;
                }
            }
            
            return filterCompletions(availableCommands, args[0]);
        }

        String subcommand = args[0].toLowerCase();

        switch (subcommand) {
            case "join":
                return handleJoinTabComplete(sender, args);
            case "start":
                return handleStartTabComplete(sender, args);
            case "stop":
                return handleStopTabComplete(sender, args);
            case "classement":
                return handleClassementTabComplete(sender, args);
            case "reload":
                return handleReloadTabComplete(sender, args);
            default:
                return new ArrayList<>();
        }
    }

    private List<String> handleJoinTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        if (!sender.hasPermission("decathlon.user") && !sender.isOp()) {
            return new ArrayList<>();
        }
        
        if (args.length == 2) {
            // Afficher les jeux disponibles
            return filterCompletions(
                Arrays.stream(Games.values())
                    .map(Games::getDisplayName)
                    .collect(Collectors.toList()),
                args[1]
            );
        }

        if (args.length == 3) {
            // Afficher les arènes du jeu sélectionné
            String gameName = args[1];
            Games game = getGameByName(gameName);
            if (game != null) {
                return filterCompletions(game.getArenes(), args[2]);
            }
            return new ArrayList<>();
        }

        return new ArrayList<>();
    }

    private List<String> handleStartTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        if (!sender.hasPermission("decathlon.admin") && !sender.isOp()) {
            return new ArrayList<>();
        }
        
        if (args.length == 2) {
            // Afficher les jeux disponibles
            return filterCompletions(
                Arrays.stream(Games.values())
                    .map(Games::getDisplayName)
                    .collect(Collectors.toList()),
                args[1]
            );
        }

        if (args.length == 3) {
            // Afficher les arènes du jeu sélectionné
            String gameName = args[1];
            Games game = getGameByName(gameName);
            if (game != null) {
                return filterCompletions(game.getArenes(), args[2]);
            }
            return new ArrayList<>();
        }

        return new ArrayList<>();
    }

    private List<String> handleStopTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        if (!sender.hasPermission("decathlon.admin") && !sender.isOp()) {
            return new ArrayList<>();
        }
        
        // La commande stop n'a pas besoin d'arguments supplémentaires
        return new ArrayList<>();
    }

    private List<String> handleClassementTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        if (args.length == 2) {
            // Afficher les options de classement
            List<String> completions = new ArrayList<>();
            completions.add("global");
            
            // Ajouter les jeux disponibles
            for (Games game : Games.values()) {
                completions.add(game.getDisplayName());
            }
            
            // Ajouter les numéros de jeux (1-10)
            for (int i = 1; i <= 10; i++) {
                completions.add(String.valueOf(i));
            }
            
            return filterCompletions(completions, args[1]);
        }

        return new ArrayList<>();
    }

    private List<String> handleReloadTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        if (!sender.hasPermission("decathlon.reload") && !sender.isOp()) {
            return new ArrayList<>();
        }
        
        // La commande reload n'a pas besoin d'arguments supplémentaires
        return new ArrayList<>();
    }

    /**
     * Filtre les complétions selon le texte saisi
     */
    private List<String> filterCompletions(List<String> completions, String input) {
        if (input == null || input.isEmpty()) {
            return completions;
        }
        
        return completions.stream()
            .filter(completion -> completion.toLowerCase().startsWith(input.toLowerCase()))
            .collect(Collectors.toList());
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







