package fr.mathis_bruel.endorah.decathlonGAHE.manager;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class GameHistoryEntry {
    private final int gameNumber;
    private final String gameName;
    private final long timestamp;
    private final Map<String, String> rankings;

    public GameHistoryEntry(int gameNumber, String gameName, long timestamp, Map<String, String> rankings) {
        this.gameNumber = gameNumber;
        this.gameName = gameName;
        this.timestamp = timestamp;
        this.rankings = Map.copyOf(rankings);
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
        return Map.copyOf(rankings);
    }

    public String getFormattedDate() {
        LocalDateTime dateTime = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(timestamp), 
            ZoneId.systemDefault()
        );
        return dateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }

    public int getParticipantCount() {
        return rankings.size();
    }

    public String getWinner() {
        return rankings.entrySet().stream()
            .max((e1, e2) -> {
                try {
                    float score1 = Float.parseFloat(e1.getValue().replace(",", "."));
                    float score2 = Float.parseFloat(e2.getValue().replace(",", "."));
                    return Float.compare(score1, score2);
                } catch (NumberFormatException e) {
                    return 0;
                }
            })
            .map(Map.Entry::getKey)
            .orElse("Aucun");
    }

    @Override
    public String toString() {
        return String.format("Jeu #%d: %s (%s) - %d participants", 
            gameNumber, gameName, getFormattedDate(), getParticipantCount());
    }
}
