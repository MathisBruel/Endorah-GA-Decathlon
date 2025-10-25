package fr.mathis_bruel.endorah.decathlonGAHE.manager;

import fr.mathis_bruel.endorah.jump.event.GameEndEvent;
import fr.mathis_bruel.endorah.jump.model.Arena;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

public enum Games {
    JUMP(
            "Jump",
            fr.mathis_bruel.endorah.jump.Main.getInstance(),
            Arrays.asList("Arene"),
            (player, arenaname) -> {
                Arena arena = fr.mathis_bruel.endorah.jump.Main.getInstance().getArenaManager().getArena(arenaname);
                if(arena != null)
                    fr.mathis_bruel.endorah.jump.Main.getInstance().getArenaManager().joinArena(player, arena);
            },
            (arenaname) -> {
                Arena arena = fr.mathis_bruel.endorah.jump.Main.getInstance().getArenaManager().getArena(arenaname);
                if(arena != null)
                    fr.mathis_bruel.endorah.jump.Main.getInstance().getArenaManager().forceStartArena(arena);
            },
            (player) -> {
                Arena arena = fr.mathis_bruel.endorah.jump.Main.getInstance().getArenaManager().getPlayerArena(player);
                if(arena != null)
                    fr.mathis_bruel.endorah.jump.Main.getInstance().getArenaManager().removePlayer(player);
            },
            (arenaname) -> {
                Arena arena = fr.mathis_bruel.endorah.jump.Main.getInstance().getArenaManager().getArena(arenaname);
                return arena != null;
            }

    )
    ;

    private String displayName;
    private JavaPlugin plugin;
    private List<String> arenes;
    private BiConsumer<Player, String> joinHandler;
    private Consumer<String> startHandler;
    private Consumer<Player> leaveHandler;
    private Function<String, Boolean> arenaExistsHandler;
    private HashMap<Player, String> classement;

    Games(String displayName, JavaPlugin plugin, List<String> arenes, BiConsumer<Player, String> joinHandler, Consumer<String> startHandler, Consumer<Player> leaveHandler, Function<String, Boolean> arenaExistsHandler) {
        this.displayName = displayName;
        this.plugin = plugin;
        this.arenes = arenes;
        this.joinHandler = joinHandler;
        this.startHandler = startHandler;
        this.leaveHandler = leaveHandler;
        this.arenaExistsHandler = arenaExistsHandler;
        this.classement = new HashMap<>();
    }

    public String getDisplayName() {
        return displayName;
    }

    public JavaPlugin getPlugin() {
        return plugin;
    }

    public List<String> getArenes() {
        return arenes;
    }

    public BiConsumer<Player, String> getJoinHandler() {
        return joinHandler;
    }

    public Consumer<String> getStartHandler() {
        return startHandler;
    }

    public Consumer<Player> getLeaveHandler() {
        return leaveHandler;
    }

    public Function<String, Boolean> getArenaExistsHandler() {
        return arenaExistsHandler;
    }

    public HashMap<Player, String> getClassement() {
        return classement;
    }

    public void setClassement(HashMap<Player, String> classement) {
        this.classement = classement;
    }

    /**
     * Obtient un jeu par son nom d'affichage
     * @param displayName Le nom d'affichage du jeu
     * @return Le jeu correspondant, ou null si non trouvé
     */
    public static Games getGameByDisplayName(String displayName) {
        for (Games game : Games.values()) {
            if (game.getDisplayName().equalsIgnoreCase(displayName)) {
                return game;
            }
        }
        return null;
    }

    /**
     * Obtient la liste de tous les jeux disponibles
     * @return Liste des jeux
     */
    public static List<Games> getAllGames() {
        return Arrays.asList(Games.values());
    }

    /**
     * Vérifie si un jeu existe par son nom
     * @param name Le nom du jeu
     * @return true si le jeu existe, false sinon
     */
    public static boolean exists(String name) {
        try {
            Games.valueOf(name.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Obtient un jeu par son nom (insensible à la casse)
     * @param name Le nom du jeu
     * @return Le jeu correspondant, ou null si non trouvé
     */
    public static Games getGame(String name) {
        try {
            return Games.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
