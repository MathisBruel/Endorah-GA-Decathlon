package fr.mathis_bruel.endorah.decathlonGAHE.manager;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class WebManager {
    private String host;
    private int port;
    private String url;
    private HttpServer server;
    private Path webRoot;
    private final Map<Integer, GameState> gameStates = new ConcurrentHashMap<>();

    // Classe interne pour représenter l'état d'un jeu
    public static class GameState {
        public int gameNumber;
        public String gameName;
        public String status; // "unavailable", "in-progress", "finished"
        public Map<String, String> rankings; // Nom du joueur -> Score

        public GameState(int gameNumber, String status) {
            this.gameNumber = gameNumber;
            this.status = status;
            this.gameName = "? ? ?";
            this.rankings = new HashMap<>();
        }
    }

    public WebManager(String host, int port, String url) {
        this.host = host;
        this.port = port;
        this.url = url;

        for (int i = 1; i <= 10; i++) {
            gameStates.put(i, new GameState(i, "unavailable"));
        }

        File webFolder = new File(Main.getInstance().getDataFolder(), "web");
        if (!webFolder.exists()) {
            webFolder.mkdirs();
        }

        copyWebResources(webFolder);

        this.webRoot = webFolder.toPath();

        start();
    }

    public void loadGameStates(Map<Integer, GameHistoryEntry> gameHistory, int currentGameNumber) {
        for (Map.Entry<Integer, GameHistoryEntry> entry : gameHistory.entrySet()) {
            int gameNumber = entry.getKey();
            GameHistoryEntry historyEntry = entry.getValue();
            
            GameState state = new GameState(gameNumber, "finished");
            state.gameName = historyEntry.getGameName();
            if (historyEntry.getRankings() != null) {
                state.rankings.putAll(historyEntry.getRankings());
            }
            
            gameStates.put(gameNumber, state);
        }
        
        Bukkit.getLogger().info("§a[WebManager] États des jeux chargés: " + gameHistory.size() + " jeux terminés");
    }

    private void copyWebResources(File webFolder) {
        String[] webFiles = {"index.html", "README.md"};
        String[] webDirs = {"assets/css", "assets/js", "assets/img"};

        // Créer les sous-dossiers
        for (String dir : webDirs) {
            new File(webFolder, dir).mkdirs();
        }

        // Copier les fichiers depuis les ressources
        for (String fileName : webFiles) {
            copyResourceFile("GA_classement_player/" + fileName, new File(webFolder, fileName));
        }

        // Copier les fichiers des dossiers assets
        copyResourceDirectory("GA_classement_player/assets/css", new File(webFolder, "assets/css"));
        copyResourceDirectory("GA_classement_player/assets/js", new File(webFolder, "assets/js"));
        copyResourceDirectory("GA_classement_player/assets/img", new File(webFolder, "assets/img"));

        Bukkit.getLogger().info("§a[WebManager] Fichiers web copiés dans: " + webFolder.getAbsolutePath());
    }

    // Variante qui force l'écrasement des fichiers existants
    private void copyWebResourcesForce(File webFolder) {
        String[] webFiles = {"index.html", "README.md"};
        String[] webDirs = {"assets/css", "assets/js", "assets/img"};

        // Créer les sous-dossiers
        for (String dir : webDirs) {
            new File(webFolder, dir).mkdirs();
        }

        // Copier les fichiers depuis les ressources (écrasement)
        for (String fileName : webFiles) {
            copyResourceFileForce("GA_classement_player/" + fileName, new File(webFolder, fileName));
        }

        // Copier les fichiers des dossiers assets
        copyResourceDirectoryForce("GA_classement_player/assets/css", new File(webFolder, "assets/css"));
        copyResourceDirectoryForce("GA_classement_player/assets/js", new File(webFolder, "assets/js"));
        copyResourceDirectoryForce("GA_classement_player/assets/img", new File(webFolder, "assets/img"));

        Bukkit.getLogger().info("§a[WebManager] (force) Fichiers web copiés dans: " + webFolder.getAbsolutePath());
    }

    private void copyResourceFile(String resourcePath, File destination) {
        try {
            if (destination.exists()) {
                return; // Ne pas écraser les fichiers existants
            }

            var inputStream = Main.getInstance().getResource(resourcePath);
            if (inputStream == null) {
                Bukkit.getLogger().warning("§e[WebManager] Ressource introuvable: " + resourcePath);
                return;
            }

            Files.copy(inputStream, destination.toPath());
            inputStream.close();
        } catch (IOException e) {
            Bukkit.getLogger().warning("§e[WebManager] Erreur lors de la copie de " + resourcePath + ": " + e.getMessage());
        }
    }

    // Copie en forçant l'écrasement
    private void copyResourceFileForce(String resourcePath, File destination) {
        try {
            var inputStream = Main.getInstance().getResource(resourcePath);
            if (inputStream == null) {
                Bukkit.getLogger().warning("§e[WebManager] Ressource introuvable: " + resourcePath);
                return;
            }

            Files.copy(inputStream, destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
            inputStream.close();
        } catch (IOException e) {
            Bukkit.getLogger().warning("§e[WebManager] Erreur lors de la copie de " + resourcePath + ": " + e.getMessage());
        }
    }

    private void copyResourceDirectory(String resourceDir, File destDir) {
        try {
            java.net.URI uri = Main.class.getProtectionDomain().getCodeSource().getLocation().toURI();
            File jarFile = new File(uri);

            if (jarFile.isFile()) {
                // Mode production (JAR)
                java.util.jar.JarFile jar = null;
                try {
                    jar = new java.util.jar.JarFile(jarFile);
                    java.util.Enumeration<java.util.jar.JarEntry> entries = jar.entries();
                    while (entries.hasMoreElements()) {
                        java.util.jar.JarEntry entry = entries.nextElement();
                        String entryName = entry.getName();

                        if (entryName.startsWith(resourceDir + "/") && !entry.isDirectory()) {
                            String fileName = entryName.substring(entryName.lastIndexOf('/') + 1);
                            File destFile = new File(destDir, fileName);

                            if (!destFile.exists()) {
                                java.io.InputStream is = null;
                                try {
                                    is = jar.getInputStream(entry);
                                    Files.copy(is, destFile.toPath());
                                } finally {
                                    if (is != null) {
                                        is.close();
                                    }
                                }
                            }
                        }
                    }
                } finally {
                    if (jar != null) {
                        jar.close();
                    }
                }
            } else {
                // Mode développement (dossier)
                java.net.URL resourceUrl = Main.class.getClassLoader().getResource(resourceDir);
                if (resourceUrl != null) {
                    Path resourcePath = Paths.get(resourceUrl.toURI());
                    java.util.stream.Stream<Path> walk = Files.walk(resourcePath);
                    try {
                        walk.filter(Files::isRegularFile)
                            .forEach(source -> {
                                try {
                                    File destFile = new File(destDir, source.getFileName().toString());
                                    if (!destFile.exists()) {
                                        Files.copy(source, destFile.toPath());
                                    }
                                } catch (IOException e) {
                                    Bukkit.getLogger().warning("§e[WebManager] Erreur copie: " + e.getMessage());
                                }
                            });
                    } finally {
                        walk.close();
                    }
                }
            }
        } catch (Exception e) {
            Bukkit.getLogger().warning("§e[WebManager] Erreur lors de la copie du dossier " + resourceDir + ": " + e.getMessage());
        }
    }

    // Copie d'un dossier en forçant l'écrasement
    private void copyResourceDirectoryForce(String resourceDir, File destDir) {
        try {
            java.net.URI uri = Main.class.getProtectionDomain().getCodeSource().getLocation().toURI();
            File jarFile = new File(uri);

            if (jarFile.isFile()) {
                // Mode production (JAR)
                java.util.jar.JarFile jar = null;
                try {
                    jar = new java.util.jar.JarFile(jarFile);
                    java.util.Enumeration<java.util.jar.JarEntry> entries = jar.entries();
                    while (entries.hasMoreElements()) {
                        java.util.jar.JarEntry entry = entries.nextElement();
                        String entryName = entry.getName();

                        if (entryName.startsWith(resourceDir + "/") && !entry.isDirectory()) {
                            String fileName = entryName.substring(entryName.lastIndexOf('/') + 1);
                            File destFile = new File(destDir, fileName);

                            java.io.InputStream is = null;
                            try {
                                is = jar.getInputStream(entry);
                                Files.copy(is, destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                            } finally {
                                if (is != null) {
                                    is.close();
                                }
                            }
                        }
                    }
                } finally {
                    if (jar != null) {
                        jar.close();
                    }
                }
            } else {
                // Mode développement (dossier)
                java.net.URL resourceUrl = Main.class.getClassLoader().getResource(resourceDir);
                if (resourceUrl != null) {
                    Path resourcePath = Paths.get(resourceUrl.toURI());
                    java.util.stream.Stream<Path> walk = Files.walk(resourcePath);
                    try {
                        walk.filter(Files::isRegularFile)
                            .forEach(source -> {
                                try {
                                    File destFile = new File(destDir, source.getFileName().toString());
                                    Files.copy(source, destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                                } catch (IOException e) {
                                    Bukkit.getLogger().warning("§e[WebManager] Erreur copie: " + e.getMessage());
                                }
                            });
                    } finally {
                        walk.close();
                    }
                }
            }
        } catch (Exception e) {
            Bukkit.getLogger().warning("§e[WebManager] Erreur lors de la copie du dossier " + resourceDir + ": " + e.getMessage());
        }
    }

    public void start() {
        try {
            server = HttpServer.create(new InetSocketAddress(host, port), 0);
            server.createContext("/", new StaticFileHandler());
            server.createContext("/api/games", new ApiGamesHandler());
            server.createContext("/api/ranking", new ApiRankingHandler());
            server.setExecutor(null);
            server.start();

            Bukkit.getLogger().info("§a[WebManager] Serveur web démarré sur "+ url);
        } catch (IOException e) {
            Bukkit.getLogger().severe("§c[WebManager] Erreur lors du démarrage du serveur web: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            Bukkit.getLogger().info("§c[WebManager] Serveur web arrêté");
        }
    }

    /**
     * Recharge les fichiers web et redémarre le serveur
     */
    public void reload() {
        try {
            stop();

            File webFolder = new File(Main.getInstance().getDataFolder(), "web");
            if (!webFolder.exists()) webFolder.mkdirs();

            copyWebResourcesForce(webFolder);

            this.webRoot = webFolder.toPath();

            // Recharger l'état des jeux depuis le GamesManager (si disponible)
            if (Main.getGamesManager() != null) {
                Main.getGamesManager().loadDecathlonData();
            }

            start();

            Bukkit.getLogger().info("§a[WebManager] Reload effectué");
        } catch (Exception e) {
            Bukkit.getLogger().severe("§c[WebManager] Erreur lors du reload: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Définit un jeu comme non dévoilé
     */
    public void setGameUnavailable(int gameNumber) {
        if (gameNumber >= 1 && gameNumber <= 10) {
            gameStates.put(gameNumber, new GameState(gameNumber, "unavailable"));
        }
    }

    /**
     * Définit un jeu comme en cours
     */
    public void setGameInProgress(int gameNumber, String gameName) {
        if (gameNumber >= 1 && gameNumber <= 10) {
            GameState state = new GameState(gameNumber, "in-progress");
            state.gameName = gameName;
            gameStates.put(gameNumber, state);
        }
    }

    /**
     * Définit un jeu comme terminé avec les classements
     */
    public void setGameFinished(int gameNumber, String gameName, HashMap<Player, String> rankings) {
        if (gameNumber >= 1 && gameNumber <= 10) {
            GameState state = new GameState(gameNumber, "finished");
            state.gameName = gameName;
            // Convertir les Player en String (nom du joueur)
            rankings.forEach((player, score) -> state.rankings.put(player.getName(), score));
            gameStates.put(gameNumber, state);
        }
    }

    /**
     * Récupère tous les états des jeux
     */
    public Map<Integer, GameState> getGameStates() {
        return new HashMap<>(gameStates);
    }

    private class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String requestPath = exchange.getRequestURI().getPath();

            if (requestPath.equals("/")) {
                requestPath = "/index.html";
            }

            Path filePath = webRoot.resolve(requestPath.substring(1)).normalize();

            if (!filePath.startsWith(webRoot)) {
                sendResponse(exchange, 403, "Forbidden");
                return;
            }

            File file = filePath.toFile();

            if (!file.exists() || file.isDirectory()) {
                sendResponse(exchange, 404, "File Not Found");
                return;
            }

            String contentType = getContentType(filePath.toString());
            byte[] fileContent = Files.readAllBytes(filePath);

            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, fileContent.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(fileContent);
            }
        }

        private void sendResponse(HttpExchange exchange, int statusCode, String message) throws IOException {
            byte[] response = message.getBytes();
            exchange.sendResponseHeaders(statusCode, response.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }
        }

        private String getContentType(String filePath) {
            if (filePath.endsWith(".html")) return "text/html; charset=UTF-8";
            if (filePath.endsWith(".css")) return "text/css; charset=UTF-8";
            if (filePath.endsWith(".js")) return "application/javascript; charset=UTF-8";
            if (filePath.endsWith(".json")) return "application/json; charset=UTF-8";
            if (filePath.endsWith(".png")) return "image/png";
            if (filePath.endsWith(".jpg") || filePath.endsWith(".jpeg")) return "image/jpeg";
            if (filePath.endsWith(".gif")) return "image/gif";
            if (filePath.endsWith(".svg")) return "image/svg+xml";
            if (filePath.endsWith(".ico")) return "image/x-icon";
            return "application/octet-stream";
        }
    }

    private class ApiGamesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
                sendJsonResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
                return;
            }

            try {
                StringBuilder jsonBuilder = new StringBuilder();
                jsonBuilder.append("{\"games\": {");

                boolean first = true;
                for (int i = 1; i <= 10; i++) {
                    GameState state = gameStates.get(i);
                    if (!first) jsonBuilder.append(",");
                    first = false;

                    jsonBuilder.append("\"" + i + "\": {");
                    jsonBuilder.append("\"gameNumber\":").append(state.gameNumber).append(",");
                    jsonBuilder.append("\"gameName\":\"").append(escapeJson(state.gameName)).append("\",");
                    jsonBuilder.append("\"status\":\"").append(state.status).append("\",");
                    jsonBuilder.append("\"rankings\":{");

                    boolean firstRank = true;
                    if (!state.rankings.isEmpty()) {
                        var sortedRankings = state.rankings.entrySet().stream()
                                .sorted((e1, e2) -> {
                                    try {
                                        return Float.compare(
                                                Float.parseFloat(e2.getValue().replace(",", ".")), 
                                                Float.parseFloat(e1.getValue().replace(",", "."))
                                        );
                                    } catch (NumberFormatException e) {
                                        return 0;
                                    }
                                })
                                .toList()
                                .stream().filter(
                                        new java.util.function.Predicate<Map.Entry<String, String>>() {
                                            private int count = 0;
                                            @Override
                                            public boolean test(Map.Entry<String, String> entry) {
                                                if (count < 10) {
                                                    count++;
                                                    return true;
                                                }
                                                return false;
                                            }
                                        }
                                ) .collect(java.util.stream.Collectors.toList());

                        int rank = 1;
                        for (var entry : sortedRankings) {
                            if (!firstRank) jsonBuilder.append(",");
                            firstRank = false;
                            jsonBuilder.append("\"" + rank + "\":{");
                            jsonBuilder.append("\"name\":\"").append(escapeJson(entry.getKey())).append("\",");
                            jsonBuilder.append("\"score\":\"").append(escapeJson(entry.getValue())).append("\"");
                            jsonBuilder.append("}");
                            rank++;
                        }
                    }

                    jsonBuilder.append("}");
                    jsonBuilder.append("}");
                }

                jsonBuilder.append("}}");

                sendJsonResponse(exchange, 200, jsonBuilder.toString());
            } catch (Exception e) {
                Bukkit.getLogger().severe("[WebManager] Erreur lors de la génération JSON: " + e.getMessage());
                e.printStackTrace();
                sendJsonResponse(exchange, 500, "{\"error\": \"Internal server error\"}");
            }
        }

        private void sendJsonResponse(HttpExchange exchange, int statusCode, String json) throws IOException {
            byte[] response = json.getBytes();
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(statusCode, response.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }
        }

        private String escapeJson(String str) {
            return str.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
        }
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    private class ApiRankingHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
                sendJsonResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
                return;
            }

            try {
                Map<String, Float> globalRanking = Main.getGamesManager().getGlobalRanking();
                
                var sortedRanking = globalRanking.entrySet().stream()
                    .sorted((e1, e2) -> Float.compare(e2.getValue(), e1.getValue()))
                    .limit(3)
                    .toList();

                StringBuilder jsonBuilder = new StringBuilder();
                jsonBuilder.append("{\"ranking\":{");

                int rank = 1;
                boolean first = true;
                for (var entry : sortedRanking) {
                    if (!first) jsonBuilder.append(",");
                    first = false;

                    jsonBuilder.append("\"").append(rank).append("\":{");
                    jsonBuilder.append("\"name\":\"").append(escapeJson(entry.getKey())).append("\",");
                    
                    java.text.DecimalFormatSymbols symbols = new java.text.DecimalFormatSymbols();
                    symbols.setDecimalSeparator(',');
                    java.text.DecimalFormat df = new java.text.DecimalFormat("0.00", symbols);
                    String formattedScore = df.format(entry.getValue());
                    
                    jsonBuilder.append("\"score\":\"").append(formattedScore).append("\"");
                    jsonBuilder.append("}");
                    rank++;
                }

                jsonBuilder.append("}}");

                sendJsonResponse(exchange, 200, jsonBuilder.toString());
            } catch (Exception e) {
                Bukkit.getLogger().severe("[WebManager] Erreur lors de la génération du classement: " + e.getMessage());
                e.printStackTrace();
                sendJsonResponse(exchange, 500, "{\"error\": \"Internal server error\"}");
            }
        }

        private void sendJsonResponse(HttpExchange exchange, int statusCode, String json) throws IOException {
            byte[] response = json.getBytes();
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(statusCode, response.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }
        }

        private String escapeJson(String str) {
            return str.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
        }
    }
}
