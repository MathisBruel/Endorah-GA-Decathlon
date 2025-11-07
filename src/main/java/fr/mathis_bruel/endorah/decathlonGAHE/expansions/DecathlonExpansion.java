package fr.mathis_bruel.endorah.decathlonGAHE.expansions;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import fr.mathis_bruel.endorah.decathlonGAHE.manager.GameHistoryEntry;
import fr.mathis_bruel.endorah.decathlonGAHE.manager.GamesManager;
import fr.mathis_bruel.endorah.decathlonGAHE.manager.WebManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.stream.Collectors;

public class DecathlonExpansion extends PlaceholderExpansion {

    private final Main plugin;

    public DecathlonExpansion(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "decathlon";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Mathis_Bruel";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        GamesManager gamesManager = Main.getGamesManager();
        WebManager webManager = Main.getInstance().getWebManager();
        
        if (gamesManager == null || webManager == null) {
            return "§cErreur";
        }

        switch (params.toLowerCase()) {
            // Informations générales
            case "current_game":
                return String.valueOf(gamesManager.getCurrentGameNumber());
            
            case "total_games":
                return String.valueOf(gamesManager.getGameHistory().size());
            
            case "active_game":
                Map<Integer, WebManager.GameState> gameStates = webManager.getGameStates();
                for (Map.Entry<Integer, WebManager.GameState> entry : gameStates.entrySet()) {
                    if ("in-progress".equals(entry.getValue().status)) {
                        return String.valueOf(entry.getKey());
                    }
                }
                return "Aucun";
            
            case "active_game_name":
                gameStates = webManager.getGameStates();
                for (Map.Entry<Integer, WebManager.GameState> entry : gameStates.entrySet()) {
                    if ("in-progress".equals(entry.getValue().status)) {
                        return entry.getValue().gameName;
                    }
                }
                return "Aucun";
            
            // Classement global
            case "global_ranking":
                Map<String, Float> globalRanking = gamesManager.getGlobalRanking();
                return globalRanking.entrySet().stream()
                    .sorted(Map.Entry.<String, Float>comparingByValue().reversed())
                    .limit(10)
                    .map(entry -> entry.getKey() + ": " + String.format("%.2f", entry.getValue()))
                    .collect(Collectors.joining(", "));
            
            case "global_ranking_top":
                globalRanking = gamesManager.getGlobalRanking();
                return globalRanking.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(entry -> entry.getKey() + " (" + String.format("%.2f", entry.getValue()) + ")")
                    .orElse("Aucun");
            
            // Informations sur le joueur
            case "player_score":
                if (player == null) return "§cJoueur non trouvé";
                String playerName = player.getName();
                globalRanking = gamesManager.getGlobalRanking();
                Float score = globalRanking.get(playerName);
                return score != null ? String.format("%.2f", score) : "0.00";
            
            case "player_rank":
                if (player == null) return "§cJoueur non trouvé";
                playerName = player.getName();
                globalRanking = gamesManager.getGlobalRanking();
                if (!globalRanking.containsKey(playerName)) return "Non classé";
                
                int rank = 1;
                Float playerScore = globalRanking.get(playerName);
                for (Map.Entry<String, Float> entry : globalRanking.entrySet()) {
                    if (entry.getValue() > playerScore) {
                        rank++;
                    }
                }
                return String.valueOf(rank);
            
            // Historique des jeux
            case "last_game":
                Map<Integer, GameHistoryEntry> gameHistory = gamesManager.getGameHistory();
                if (gameHistory.isEmpty()) return "Aucun";
                
                GameHistoryEntry lastGame = gameHistory.values().stream()
                    .max((g1, g2) -> Long.compare(g1.getTimestamp(), g2.getTimestamp()))
                    .orElse(null);
                return lastGame != null ? lastGame.getGameName() : "Aucun";
            
            case "last_game_winner":
                gameHistory = gamesManager.getGameHistory();
                if (gameHistory.isEmpty()) return "Aucun";
                
                lastGame = gameHistory.values().stream()
                    .max((g1, g2) -> Long.compare(g1.getTimestamp(), g2.getTimestamp()))
                    .orElse(null);
                return lastGame != null ? lastGame.getWinner() : "Aucun";
            
            case "last_game_date":
                gameHistory = gamesManager.getGameHistory();
                if (gameHistory.isEmpty()) return "Aucun";
                
                lastGame = gameHistory.values().stream()
                    .max((g1, g2) -> Long.compare(g1.getTimestamp(), g2.getTimestamp()))
                    .orElse(null);
                return lastGame != null ? lastGame.getFormattedDate() : "Aucun";
            
            // États des jeux individuels
            case "game_1_status":
            case "game_2_status":
            case "game_3_status":
            case "game_4_status":
            case "game_5_status":
            case "game_6_status":
            case "game_7_status":
            case "game_8_status":
            case "game_9_status":
            case "game_10_status":
                int gameNumber = Integer.parseInt(params.split("_")[1]);
                WebManager.GameState gameState = webManager.getGameStates().get(gameNumber);
                if (gameState == null) return "§cErreur";
                
                switch (gameState.status) {
                    case "finished": return "§aTerminé";
                    case "in-progress": return "§eEn cours";
                    case "unavailable": return "§cIndisponible";
                    default: return "§7Inconnu";
                }
            
            case "game_1_name":
            case "game_2_name":
            case "game_3_name":
            case "game_4_name":
            case "game_5_name":
            case "game_6_name":
            case "game_7_name":
            case "game_8_name":
            case "game_9_name":
            case "game_10_name":
                gameNumber = Integer.parseInt(params.split("_")[1]);
                gameState = webManager.getGameStates().get(gameNumber);
                return gameState != null ? gameState.gameName : "Aucun";
            
            // Statistiques avancées
            case "games_finished":
                return String.valueOf(gamesManager.getGameHistory().size());
            
            case "games_in_progress":
                return String.valueOf(webManager.getGameStates().values().stream()
                    .mapToInt(state -> "in-progress".equals(state.status) ? 1 : 0)
                    .sum());
            
            case "total_participants":
                return String.valueOf(gamesManager.getGlobalRanking().size());
            
            // URL du site web
            case "website_url":
                return Main.getInstance().getConfig().getString("web.url", "http://localhost:8080");
            
            // Placeholders pour rang spécifique (format: rankof_X_global ou rankof_X_game_Y ou scoreof_X_global ou scoreof_X_game_Y)
            default:
                if (params.startsWith("rankof_") || params.startsWith("scoreof_")) {
                    return handleRankOfPlaceholder(params, gamesManager, webManager);
                }
                return null;
        }
    }

    private String handleRankOfPlaceholder(String params, GamesManager gamesManager, WebManager webManager) {
        // Format: rankof_X_global ou rankof_X_game_Y ou scoreof_X_global ou scoreof_X_game_Y
        String[] parts = params.split("_");
        
        if (parts.length < 3) {
            return "§cFormat invalide";
        }
        
        try {
            int rank = Integer.parseInt(parts[1]);
            if (rank < 1) {
                return "§cRang invalide";
            }
            
            boolean isScore = parts[0].equals("scoreof");
            
            if (parts[2].equals("global")) {
                // Classement global
                Map<String, Float> globalRanking = gamesManager.getGlobalRanking();
                if (globalRanking.isEmpty()) {
                    return isScore ? "0.00" : "Aucun";
                }
                
                String playerAtRank = globalRanking.entrySet().stream()
                    .sorted(Map.Entry.<String, Float>comparingByValue().reversed())
                    .skip(rank - 1)
                    .findFirst()
                    .map(Map.Entry::getKey)
                    .orElse(null);
                
                if (playerAtRank == null) {
                    return isScore ? "0.00" : "Aucun";
                }
                
                if (isScore) {
                    Float score = globalRanking.get(playerAtRank);
                    return score != null ? String.format("%.2f", score) : "0.00";
                } else {
                    return playerAtRank;
                }
                
            } else if (parts[2].equals("game") && parts.length >= 4) {
                // Classement d'un jeu spécifique
                int gameNumber = Integer.parseInt(parts[3]);
                if (gameNumber < 1 || gameNumber > 10) {
                    return "§cNuméro de jeu invalide";
                }
                
                Map<Integer, GameHistoryEntry> gameHistory = gamesManager.getGameHistory();
                GameHistoryEntry gameEntry = gameHistory.get(gameNumber);
                
                if (gameEntry == null || gameEntry.getRankings().isEmpty()) {
                    return isScore ? "0.00" : "Aucun";
                }
                
                // Trier les joueurs par score (du plus haut au plus bas, comme sur le site web)
                String playerAtRank = gameEntry.getRankings().entrySet().stream()
                    .sorted((e1, e2) -> {
                        try {
                            float score1 = Float.parseFloat(e1.getValue().replace(",", "."));
                            float score2 = Float.parseFloat(e2.getValue().replace(",", "."));
                            return Float.compare(score2, score1); // Inversé pour avoir le plus haut en premier
                        } catch (NumberFormatException e) {
                            return 0;
                        }
                    })
                    .skip(rank - 1)
                    .findFirst()
                    .map(Map.Entry::getKey)
                    .orElse(null);
                
                if (playerAtRank == null) {
                    return isScore ? "0.00" : "Aucun";
                }
                
                if (isScore) {
                    String scoreStr = gameEntry.getRankings().get(playerAtRank);
                    try {
                        float score = Float.parseFloat(scoreStr.replace(",", "."));
                        return String.format("%.2f", score);
                    } catch (NumberFormatException e) {
                        return "0.00";
                    }
                } else {
                    return playerAtRank;
                }
            }
            
        } catch (NumberFormatException e) {
            return "§cFormat invalide";
        }
        
        return "§cFormat invalide";
    }
}
