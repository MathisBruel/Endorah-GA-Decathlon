package fr.mathis_bruel.endorah.decathlonGAHE;

import fr.mathis_bruel.endorah.decathlonGAHE.commands.DecathlonCommand;
import fr.mathis_bruel.endorah.decathlonGAHE.commands.DecathlonTabCompleter;
import fr.mathis_bruel.endorah.decathlonGAHE.expansions.DecathlonExpansion;
import fr.mathis_bruel.endorah.decathlonGAHE.listeners.ListenerManager;
import fr.mathis_bruel.endorah.decathlonGAHE.manager.GamesManager;
import fr.mathis_bruel.endorah.decathlonGAHE.manager.WebManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

    private static final String PREFIX = "§f[§bDecathlon§f] §7| §6";
    private static Main instance;
    private ListenerManager listenerManager;

    private static GamesManager gamesManager;

    private WebManager webManager;

    @Override
    public void onEnable() {
        Bukkit.getServer().getConsoleSender().sendMessage("§6-------------------------------------");
        Bukkit.getServer().getConsoleSender().sendMessage("\n" +
                "§b\n" +
                "§b /$$$$$$$                                  /$$     /$$       /$$                    \n" +
                "§b| $$__  $$                                | $$    | $$      | $$                    \n" +
                "§b| $$  \\ $$  /$$$$$$   /$$$$$$$  /$$$$$$  /$$$$$$  | $$$$$$$ | $$  /$$$$$$  /$$$$$$$ \n" +
                "§b| $$  | $$ /$$__  $$ /$$_____/ |____  $$|_  $$_/  | $$__  $$| $$ /$$__  $$| $$__  $$\n" +
                "§b| $$  | $$| $$$$$$$$| $$        /$$$$$$$  | $$    | $$  \\ $$| $$| $$  \\ $$| $$  \\ $$\n" +
                "§b| $$  | $$| $$_____/| $$       /$$__  $$  | $$ /$$| $$  | $$| $$| $$  | $$| $$  | $$\n" +
                "§b| $$$$$$$/|  $$$$$$$|  $$$$$$$|  $$$$$$$  |  $$$$/| $$  | $$| $$|  $$$$$$/| $$  | $$\n" +
                "§b|_______/  \\_______/ \\_______/ \\_______/   \\___/  |__/  |__/|__/ \\______/ |__/  |__/"+
                "§b\n");
        Bukkit.getServer().getConsoleSender().sendMessage("§6-------------------------------------");
        Bukkit.getServer().getConsoleSender().sendMessage("§6| §bDecathlon Plugin §6- §7Plugin enabled");
        Bukkit.getServer().getConsoleSender().sendMessage("§6| §bDecathlon Plugin §6- §7Plugin by §bMathis Bruel");
        Bukkit.getServer().getConsoleSender().sendMessage("§6| §bDecathlon Plugin §6- §7For §bEndorah");
        Bukkit.getServer().getConsoleSender().sendMessage("§6-------------------------------------");

        this.instance = this;
        saveDefaultConfig();
        this.listenerManager = new ListenerManager(this);
        this.listenerManager.registerListener();

        this.webManager = new WebManager(this.getConfig().getString("web.host"), this.getConfig().getInt("web.port"), this.getConfig().getString("web.url"));
        
        gamesManager = new GamesManager();
        gamesManager.initialize();

        getCommand("decathlon").setTabCompleter(new DecathlonTabCompleter());
        getCommand("decathlon").setExecutor(new DecathlonCommand());

        // Enregistrer l'expansion PlaceholderAPI
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new DecathlonExpansion(this).register();
            Bukkit.getLogger().info("§a[DecathlonGAHE] Extension PlaceholderAPI enregistrée avec succès!");
        } else {
            Bukkit.getLogger().warning("§c[DecathlonGAHE] PlaceholderAPI n'est pas installé! Les placeholders ne fonctionneront pas.");
        }
    }

    @Override
    public void onDisable() {
        if (webManager != null) {
            webManager.stop();
        }

        Bukkit.getServer().getConsoleSender().sendMessage("§6-------------------------------------");
        Bukkit.getServer().getConsoleSender().sendMessage("\n" +
                "§c\n" +
                "§c /$$$$$$$                                  /$$     /$$       /$$                    \n" +
                "§c| $$__  $$                                | $$    | $$      | $$                    \n" +
                "§c| $$  \\ $$  /$$$$$$   /$$$$$$$  /$$$$$$  /$$$$$$  | $$$$$$$ | $$  /$$$$$$  /$$$$$$$ \n" +
                "§c| $$  | $$ /$$__  $$ /$$_____/ |____  $$|_  $$_/  | $$__  $$| $$ /$$__  $$| $$__  $$\n" +
                "§c| $$  | $$| $$$$$$$$| $$        /$$$$$$$  | $$    | $$  \\ $$| $$| $$  \\ $$| $$  \\ $$\n" +
                "§c| $$  | $$| $$_____/| $$       /$$__  $$  | $$ /$$| $$  | $$| $$| $$  | $$| $$  | $$\n" +
                "§c| $$$$$$$/|  $$$$$$$|  $$$$$$$|  $$$$$$$  |  $$$$/| $$  | $$| $$|  $$$$$$/| $$  | $$\n" +
                "§c|_______/  \\_______/ \\_______/ \\_______/   \\___/  |__/  |__/|__/ \\______/ |__/  |__/"+
                "§c\n");
        Bukkit.getServer().getConsoleSender().sendMessage("§6-------------------------------------");
        Bukkit.getServer().getConsoleSender().sendMessage("§6| §bDecathlon Plugin §6- §7Plugin disable");
        Bukkit.getServer().getConsoleSender().sendMessage("§6| §bDecathlon Plugin §6- §7Plugin by §bMathis Bruel");
        Bukkit.getServer().getConsoleSender().sendMessage("§6| §bDecathlon Plugin §6- §7For §bEndorah");
        Bukkit.getServer().getConsoleSender().sendMessage("§6-------------------------------------");
    }

    public String getPrefix() {
        return PREFIX;
    }

    public static Main getInstance() {
        return instance;
    }

    public static void setInstance(Main instance) {
        Main.instance = instance;
    }

    public ListenerManager getListenerManager() {
        return listenerManager;
    }

    public static GamesManager getGamesManager() {
        return gamesManager;
    }

    public WebManager getWebManager() {
        return webManager;
    }
}
