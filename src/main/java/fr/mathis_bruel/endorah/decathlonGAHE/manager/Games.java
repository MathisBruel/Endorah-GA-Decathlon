package fr.mathis_bruel.endorah.decathlonGAHE.manager;

import fr.ethyla.api.TagApi;
import fr.ethyla.api.TagLoader;
import fr.mathis_bruel.endorah.jump.model.Arena;
import net.endorah.speedminer.core.GameStatus;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import tntrun.messages.Messages;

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
            new ArrayList<>(fr.mathis_bruel.endorah.jump.Main.getInstance().getArenaManager().getArenas()
                    .stream()
                    .map(Arena::getName)
                    .collect(java.util.stream.Collectors.toList())),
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

    ),
    DROPPER(
        "Dropper",
            fr.mathis_bruel.endorah.dropper.Main.getInstance(),
        new ArrayList<>(fr.mathis_bruel.endorah.dropper.Main.getInstance().getManager().getArenaManager().getAllArenas()
                .stream()
                .map(fr.mathis_bruel.endorah.dropper.manager.Arene::getName)
                .collect(java.util.stream.Collectors.toList())),
        (player, arenaname) -> {
            fr.mathis_bruel.endorah.dropper.manager.Arene arena = fr.mathis_bruel.endorah.dropper.Main.getInstance().getManager().getArenaManager().getArenaByName(arenaname);
            if(arena != null)
                fr.mathis_bruel.endorah.dropper.Main.getInstance().getManager().joinGame(player, arena);
        },
        (arenaname) -> {
            fr.mathis_bruel.endorah.dropper.manager.Arene arena = fr.mathis_bruel.endorah.dropper.Main.getInstance().getManager().getArenaManager().getArenaByName(arenaname);
            if(arena != null)
                fr.mathis_bruel.endorah.dropper.Main.getInstance().getManager().getGames().stream()
                        .filter(game -> game.getArene().getName().equalsIgnoreCase(arenaname))
                        .findFirst()
                        .ifPresent(game -> game.forceStart());
        },
        (player) -> {
            fr.mathis_bruel.endorah.dropper.manager.Game game = fr.mathis_bruel.endorah.dropper.Main.getInstance().getManager().getPlayerGame(player);
            if(game != null)
                fr.mathis_bruel.endorah.dropper.Main.getInstance().getManager().leaveGame(player);
        },
        (arenaname) -> {
            fr.mathis_bruel.endorah.dropper.manager.Arene arena = fr.mathis_bruel.endorah.dropper.Main.getInstance().getManager().getArenaManager().getArenaByName(arenaname);
            return arena != null;
        }

    ),
    HIDEANDSEEK(
            "HideAndSeek",
            net.endorah.HideAndSeek.HideAndSeek.getInstance(),
            new ArrayList<>(net.endorah.HideAndSeek.HideAndSeek.getManager().getGames()
                    .stream()
                    .map(net.endorah.HideAndSeek.core.Game::getName)
                    .collect(java.util.stream.Collectors.toList())),
            (player, arenaname) -> {
                net.endorah.HideAndSeek.core.Game game = net.endorah.HideAndSeek.HideAndSeek.getManager().getGameByName(arenaname);
                if(game != null)
                    game.join(player);
            },
            (arenaname) -> {
                net.endorah.HideAndSeek.core.Game game = net.endorah.HideAndSeek.HideAndSeek.getManager().getGameByName(arenaname);
                if(game != null)
                    game.setStartForced(true);
            },
            (player) -> {
                net.endorah.HideAndSeek.core.Game game = net.endorah.HideAndSeek.HideAndSeek.getManager().getGameByPlayer(player);
                if(game != null)
                    game.leave(player);
            },
            (arenaname) -> {
                net.endorah.HideAndSeek.core.Game game = net.endorah.HideAndSeek.HideAndSeek.getManager().getGameByName(arenaname);
                return game != null;
            }
    ),
    BLOCKPARTY(
            "BlockParty",
            fr.mathisbruel.endorah.mfmblockparty.Main.getInstance(),
            new ArrayList<>(fr.mathisbruel.endorah.mfmblockparty.Main.getManager().getArenas()
                    .stream()
                    .map(fr.mathisbruel.endorah.mfmblockparty.game.Arena::getName)
                    .collect(java.util.stream.Collectors.toList())),
            (player, arenaname) -> {
                fr.mathisbruel.endorah.mfmblockparty.game.Arena arena = fr.mathisbruel.endorah.mfmblockparty.Main.getManager().getArena(arenaname);
                if(arena != null)
                    arena.join(player);
            },
            (arenaname) -> {
                fr.mathisbruel.endorah.mfmblockparty.game.Arena arena = fr.mathisbruel.endorah.mfmblockparty.Main.getManager().getArena(arenaname);
                if(arena != null)
                    arena.forcestart();
            },
            (player) -> {
                fr.mathisbruel.endorah.mfmblockparty.game.Arena arena = fr.mathisbruel.endorah.mfmblockparty.Main.getManager().getArena(player);
                if(arena != null)
                    arena.leave(player);
            },
            (arenaname) -> {
                fr.mathisbruel.endorah.mfmblockparty.game.Arena arena = fr.mathisbruel.endorah.mfmblockparty.Main.getManager().getArena(arenaname);
                return arena != null;
            }
    ),
    SPEEDBUILDER(
            "SpeedBuilder",
            fr.mathis_bruel.endorah.mfmspeedbuild.Main.getInstance(),
            new ArrayList<>(fr.mathis_bruel.endorah.mfmspeedbuild.Main.getManager().getArenas()
                    .stream()
                    .map(fr.mathis_bruel.endorah.mfmspeedbuild.manager.Arena::getName)
                    .collect(java.util.stream.Collectors.toList())),
            (player, arenaname) -> {
                fr.mathis_bruel.endorah.mfmspeedbuild.manager.Arena arena = fr.mathis_bruel.endorah.mfmspeedbuild.Main.getManager().getArena(arenaname);
                if(arena != null)
                    arena.join(player);
            },
            (arenaname) -> {
                fr.mathis_bruel.endorah.mfmspeedbuild.manager.Arena arena = fr.mathis_bruel.endorah.mfmspeedbuild.Main.getManager().getArena(arenaname);
                if(arena != null)
                    arena.getRunnable().forcestart();
            },
            (player) -> {
                fr.mathis_bruel.endorah.mfmspeedbuild.manager.Arena arena = fr.mathis_bruel.endorah.mfmspeedbuild.Main.getManager().getArena(player);
                if(arena != null)
                    arena.leave(player);
            },
            (arenaname) -> {
                fr.mathis_bruel.endorah.mfmspeedbuild.manager.Arena arena = fr.mathis_bruel.endorah.mfmspeedbuild.Main.getManager().getArena(arenaname);
                return arena != null;
            }
    ),
    QUAKE(
            "Quake",
            net.endorah.quake.Quake.getInstance(),
            new ArrayList<>(net.endorah.quake.arena.ArenaManager.getActiveArenaList()
                    .stream()
                    .map(net.endorah.quake.arena.Arena::getName)
                    .collect(java.util.stream.Collectors.toList())),
            (player, arenaname) -> {
                net.endorah.quake.arena.Arena arena = net.endorah.quake.arena.ArenaManager.getArena(arenaname);
                if(arena != null)
                    net.endorah.quake.arena.ArenaManager.join(player, arenaname);
            },
            (arenaname) -> {
                net.endorah.quake.arena.Arena arena = net.endorah.quake.arena.ArenaManager.getArena(arenaname);
                if(arena != null)
                    arena.startGame();
            },
            (player) -> {
                net.endorah.quake.arena.Arena arena = net.endorah.quake.arena.ArenaManager.getArena(player);
                if(arena != null)
                    net.endorah.quake.arena.ArenaManager.leave(player);
            },
            (arenaname) -> {
                net.endorah.quake.arena.Arena arena = net.endorah.quake.arena.ArenaManager.getArena(arenaname);
                return arena != null;
            }
    ),
    TNTRUN(
            "TNTRun",
            tntrun.TNTRun.getInstance(),
            new ArrayList<>(tntrun.TNTRun.getInstance().amanager.getArenasNames()),
            (player, arenaname) -> {
                tntrun.arena.Arena arena = tntrun.TNTRun.getInstance().amanager.getArenaByName(arenaname);
                if (arena.getPlayerHandler().checkJoin(player))
                    arena.getPlayerHandler().spawnPlayer(player, Messages.playerjoinedtoothers);
            },
            (arenaname) -> {
                tntrun.arena.Arena arena = tntrun.TNTRun.getInstance().amanager.getArenaByName(arenaname);
                arena.getGameHandler().forceStartByCommand();
            },
            (player) -> {
                tntrun.arena.Arena arena = tntrun.TNTRun.getInstance().amanager.getPlayerArena(player.getName());
                if (arena != null)
                    arena.getPlayerHandler().leavePlayer(player, Messages.playerlefttoplayer, Messages.playerlefttoothers);
            },
            (arenaname) -> {
                tntrun.arena.Arena arena = tntrun.TNTRun.getInstance().amanager.getArenaByName(arenaname);
                return arena != null;
            }
    ),
    SPEEDMINER(
            "SpeedMiner",
            net.endorah.speedminer.SpeedMiner.getInstance(),
            new ArrayList<>(net.endorah.speedminer.SpeedMiner.getArenaManager().getArenas()
                    .stream()
                    .map(net.endorah.speedminer.core.Arena::getName)
                    .collect(java.util.stream.Collectors.toList())),
            (player, arenaname) -> {
                net.endorah.speedminer.core.Arena arena = net.endorah.speedminer.SpeedMiner.getArenaManager().getArenaByName(arenaname);
                if(arena != null)
                    arena.join(player);
            },
            (arenaname) -> {
                net.endorah.speedminer.core.Arena arena = net.endorah.speedminer.SpeedMiner.getArenaManager().getArenaByName(arenaname);
                if(arena != null) {
                    arena.setGameStatus(GameStatus.START);
                    arena.start();
                }
            },
            (player) -> {
                net.endorah.speedminer.core.Arena arena = net.endorah.speedminer.SpeedMiner.getArenaManager().getArenaByPlayer(player);
                if(arena != null)
                    arena.leave(player);
            },
            (arenaname) -> {
                net.endorah.speedminer.core.Arena arena = net.endorah.speedminer.SpeedMiner.getArenaManager().getArenaByName(arenaname);
                return arena != null;
            }
    ),
    ITEMCOLLECTORS(
            "ItemCollectors",
            fr.mathisbruel.endorah.itemCollectors.Main.getInstance(),
            new ArrayList<>(fr.mathisbruel.endorah.itemCollectors.Main.getManager().getAllArenas()
                    .stream()
                    .map(fr.mathisbruel.endorah.itemCollectors.game.Arena::getName)
                    .collect(java.util.stream.Collectors.toList())),
            (player, arenaname) -> {
                fr.mathisbruel.endorah.itemCollectors.game.Game game = fr.mathisbruel.endorah.itemCollectors.Main.getManager().getGames().stream().filter(g -> g.getArena().getName().equalsIgnoreCase(arenaname)).findFirst().orElse(null);

                fr.mathisbruel.endorah.itemCollectors.game.Arena arena = fr.mathisbruel.endorah.itemCollectors.Main.getManager().getArena(arenaname);
                if (game == null) {
                    game = fr.mathisbruel.endorah.itemCollectors.Main.getManager().createGame(arena);
                }
                if (game.addPlayer(player)) {
                    player.sendMessage(ChatColor.GREEN + "Vous avez rejoint la partie !");
                } else {
                    player.sendMessage(ChatColor.RED + "Impossible de rejoindre la partie (partie pleine ou déjà commencée).");
                }
            },
            (arenaname) -> {
                fr.mathisbruel.endorah.itemCollectors.game.Game game = fr.mathisbruel.endorah.itemCollectors.Main.getManager().getGames().stream().filter(g -> g.getArena().getName().equalsIgnoreCase(arenaname)).findFirst().orElse(null);
                if(game != null)
                    game.forceStart();
            },
            (player) -> {
                fr.mathisbruel.endorah.itemCollectors.game.Game game = fr.mathisbruel.endorah.itemCollectors.Main.getManager().getGameByPlayer(player);
                if(game != null)
                    game.removePlayer(player);
            },
            (arenaname) -> {
                fr.mathisbruel.endorah.itemCollectors.game.Arena arena = fr.mathisbruel.endorah.itemCollectors.Main.getManager().getAllArenas().stream().filter(a -> a.getName().equalsIgnoreCase(arenaname)).findFirst().orElse(null);
                return arena != null;
            }
    ),
    TNTTAG(
            "TNTTag",
            fr.ethyla.impl.TntTag.get().getPlugin(),
            TagLoader.get().getGamesName(),
            (player, arenaname) -> {
                TagApi api = TagLoader.get();
                if(api.getGamesName().contains(arenaname)) {
                    api.joinGame(player, arenaname);
                }
            },
            (arenaname) -> {
                TagApi api = TagLoader.get();
                if(api.getGamesName().contains(arenaname)) {
                    api.forceStartGame(arenaname);
                }
            },
            (player) -> {
                TagApi api = TagLoader.get();
                api.leaveGame(player);
            },
            (arenaname) -> {
                TagApi api = TagLoader.get();
                return api.getGamesName().contains(arenaname);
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
