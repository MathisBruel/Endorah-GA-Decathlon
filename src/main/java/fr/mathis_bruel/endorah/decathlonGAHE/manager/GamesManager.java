package fr.mathis_bruel.endorah.decathlonGAHE.manager;

import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;

public class GamesManager {

    private int currentGameNumber;
    private int currentActiveGameNumber;
    private Map<Integer, GameHistoryEntry> gameHistory;
    private Map<String, Float> globalRanking;

    public GamesManager() {
        this.currentGameNumber = 0;
        this.currentActiveGameNumber = -1;
        this.gameHistory = new HashMap<>();
        this.globalRanking = new HashMap<>();
    }
    
    public void initialize() {
        loadDecathlonData();
    }

    public void startGame(Games game, String arene) {
        game.getStartHandler().accept(arene);
        currentActiveGameNumber = gameHistory.size() + 1;
        Main.getInstance().getWebManager().setGameInProgress(currentActiveGameNumber, game.getDisplayName());
        saveDecathlonData();
    }

    public void endGame(Games game, HashMap<Player, String> classment) {
        if (currentActiveGameNumber == -1) {
            Bukkit.getLogger().warning("[DecathlonGAHE] Aucun jeu actif à terminer");
            return;
        }
        
        Main.getInstance().getWebManager().setGameFinished(currentActiveGameNumber, game.getDisplayName(), classment);
        game.setClassement(classment);

        long timestamp = System.currentTimeMillis();
        
        Map<String, String> rankingsByName = new HashMap<>();
        for (Map.Entry<Player, String> entry : classment.entrySet()) {
            rankingsByName.put(entry.getKey().getName(), entry.getValue());
        }
        
        GameHistoryEntry entry = new GameHistoryEntry(
                currentActiveGameNumber,
                game.getDisplayName(),
                timestamp,
                rankingsByName
        );
        gameHistory.put(currentActiveGameNumber, entry);

        for (Map.Entry<Player, String> entryRank : classment.entrySet()) {
            String playerName = entryRank.getKey().getName();
            float score = Float.parseFloat(entryRank.getValue().replace(",", "."));
            globalRanking.put(playerName, globalRanking.getOrDefault(playerName, 0f) + score);
        }

        currentGameNumber = currentActiveGameNumber;
        currentActiveGameNumber = -1;
        saveDecathlonData();
    }

    public void loadDecathlonData() {
        FileConfiguration config = Main.getInstance().getConfig();

        currentGameNumber = config.getInt("decathlon.currentGameNumber", 0);
        currentActiveGameNumber = -1;

        gameHistory.clear();
        ConfigurationSection historySection = config.getConfigurationSection("decathlon.gameHistory");
        if (historySection != null) {
            for (String key : historySection.getKeys(false)) {
                ConfigurationSection entrySection = historySection.getConfigurationSection(key);
                if (entrySection != null) {
                    int gameNum = entrySection.getInt("gameNumber");
                    String gameName = entrySection.getString("gameName");
                    long timestamp = entrySection.getLong("timestamp");
                    
                    Map<String, String> rankings = new HashMap<>();
                    ConfigurationSection rankingsSection = entrySection.getConfigurationSection("rankings");
                    if (rankingsSection != null) {
                        for (String playerName : rankingsSection.getKeys(false)) {
                            rankings.put(playerName, rankingsSection.getString(playerName));
                        }
                    }
                    
                    gameHistory.put(gameNum, new GameHistoryEntry(gameNum, gameName, timestamp, rankings));
                }
            }
        }

        globalRanking.clear();
        ConfigurationSection rankingSection = config.getConfigurationSection("decathlon.globalRanking");
        if (rankingSection != null) {
            for (String playerName : rankingSection.getKeys(false)) {
                globalRanking.put(playerName, (float) rankingSection.getDouble(playerName));
            }
        }

        Main.getInstance().getWebManager().loadGameStates(gameHistory, currentGameNumber);
        
        Bukkit.getLogger().info("§a[DecathlonGAHE] Données chargées: " + gameHistory.size() + " jeux joués, jeu actuel: " + currentGameNumber);
    }

    public void saveDecathlonData() {
        FileConfiguration config = Main.getInstance().getConfig();

        config.set("decathlon.currentGameNumber", currentGameNumber);

        config.set("decathlon.gameHistory", null);
        for (Map.Entry<Integer, GameHistoryEntry> entry : gameHistory.entrySet()) {
            String path = "decathlon.gameHistory." + entry.getKey();
            GameHistoryEntry historyEntry = entry.getValue();
            
            config.set(path + ".gameNumber", historyEntry.getGameNumber());
            config.set(path + ".gameName", historyEntry.getGameName());
            config.set(path + ".timestamp", historyEntry.getTimestamp());
            
            for (Map.Entry<String, String> rankEntry : historyEntry.getRankings().entrySet()) {
                config.set(path + ".rankings." + rankEntry.getKey(), rankEntry.getValue());
            }
        }

        config.set("decathlon.globalRanking", null);
        for (Map.Entry<String, Float> entry : globalRanking.entrySet()) {
            config.set("decathlon.globalRanking." + entry.getKey(), entry.getValue());
        }

        Main.getInstance().saveConfig();
    }

    public String calculatePlayerScore(int rank) {
        int n = 100;
        int p = rank - 1;
        double r = 100.0 / 20.0;
        double exponent = - (double) p / (n - 1);
        double value = 2.0 * n * Math.pow(r, exponent);
        java.text.DecimalFormatSymbols symbols = new java.text.DecimalFormatSymbols();
        symbols.setDecimalSeparator(',');
        java.text.DecimalFormat df = new java.text.DecimalFormat("0.00", symbols);
        return df.format(value);
    }

    public int getCurrentGameNumber() {
        return currentGameNumber;
    }

    public Map<Integer, GameHistoryEntry> getGameHistory() {
        return new HashMap<>(gameHistory);
    }

    public Map<String, Float> getGlobalRanking() {
        return new HashMap<>(globalRanking);
    }

    public static class GameHistoryEntry {
        private int gameNumber;
        private String gameName;
        private long timestamp;
        private Map<String, String> rankings;

        public GameHistoryEntry(int gameNumber, String gameName, long timestamp, Map<String, String> rankings) {
            this.gameNumber = gameNumber;
            this.gameName = gameName;
            this.timestamp = timestamp;
            this.rankings = rankings;
        }

        public int getGameNumber() {
            return gameNumber;
        }

        public String getGameName() {
            return gameName;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public Map<String, String> getRankings() {
            return rankings;
        }
    }
}
