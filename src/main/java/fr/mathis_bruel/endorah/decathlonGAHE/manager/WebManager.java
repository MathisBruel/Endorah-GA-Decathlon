package fr.mathis_bruel.endorah.decathlonGAHE.manager;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import fr.mathis_bruel.endorah.decathlonGAHE.Main;
import org.bukkit.Bukkit;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class WebManager {
    private String host;
    private int port;
    private HttpServer server;
    private Path webRoot;

    public WebManager(String host, int port) {
        this.host = host;
        this.port = port;

        // Utilise le dossier du plugin pour stocker les fichiers web
        File webFolder = new File(Main.getInstance().getDataFolder(), "web");
        if (!webFolder.exists()) {
            webFolder.mkdirs();
        }

        // Copie automatiquement les fichiers web depuis les ressources du JAR
        copyWebResources(webFolder);

        this.webRoot = webFolder.toPath();

        start();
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

    public void start() {
        try {
            // Utilise 0.0.0.0 pour écouter sur toutes les interfaces (nécessaire dans Docker)
            server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
            server.createContext("/", new StaticFileHandler());
            server.setExecutor(null);
            server.start();

            Bukkit.getLogger().info("§a[WebManager] Serveur web démarré sur http://" + host + ":" + port);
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

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
}
