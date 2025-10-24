package fr.mathis_bruel.endorah.decathlonGAHE.manager;

import fr.mathis_bruel.endorah.jump.event.GameEndEvent;
import fr.mathis_bruel.endorah.jump.model.Arena;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public enum Games {
    JUMP(
            "Jump",
            fr.mathis_bruel.endorah.jump.Main.getInstance(),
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
            fr.mathis_bruel.endorah.jump.event.GameEndEvent.class

    )
    ;

    private String displayName;
    private JavaPlugin plugin;
    private BiConsumer<Player, String> joinHandler;
    private Consumer<String> startHandler;
    private Class<GameEndEvent> endEvent;

    Games(String displayName, JavaPlugin plugin, BiConsumer<Player, String> joinHandler, Consumer<String> startHandler, Class<GameEndEvent> endEvent) {
        this.displayName = displayName;
        this.plugin = plugin;
        this.joinHandler = joinHandler;
        this.startHandler = startHandler;
        this.endEvent = endEvent;
    }
}
