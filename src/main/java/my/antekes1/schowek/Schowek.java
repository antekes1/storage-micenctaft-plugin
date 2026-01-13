package my.antekes1.schowek;

import my.antekes1.schowek.commands.SchowekCommand;
import my.antekes1.schowek.listeners.FightListener;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class Schowek extends JavaPlugin {
    public static Logger LOGGER = LogManager.getLogger("Schowek");
    private FightListener fightListener;
    private static Schowek instance;

    public final Map<String, String, Material> materials_list = new HashMap<>(){{
        put("cobweb_limit", "cobwebs", Material.COBWEB);
        put("golden_a_limit", "golden apples", Material.GOLDEN_APPLE);
        put("perle_limit", "perls", Material.ENDER_PEARL);
        put("enchanted_g_apple_limit", "enchanted golden apples", Material.ENCHANTED_GOLDEN_APPLE);
        put("totems_limit", "totems", Material.TOTEM_OF_UNDYING);
    }};

    @Override
    public void onEnable() {
        // Plugin startup logic
        LOGGER.info("=======================");
        LOGGER.info("Dospermiony schowek started!");
        LOGGER.info("=======================");
        instance = this;

        getCommand("testcommand").setExecutor((sender, command, label, args) -> {
            if (sender instanceof Player) {
                sender.sendMessage(Component.text("Hej to testowa komenda").color(TextColor.color(0x16FF7F)));
                return true;
            } else {
                sender.sendMessage(Component.text("Only players cant execute this command").color(TextColor.color(0xFF0017)));
                return true;
            }
        });

        //config
        saveDefaultConfig();

        //event listeners

        fightListener = new FightListener();
        getServer().getPluginManager().registerEvents(fightListener, this);

        // commend
        getCommand("schowek").setExecutor(new SchowekCommand(this));

    }

    public FightListener getFightListener() {
        return fightListener;
    }

    public static Schowek getInstance() {
        return instance;
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        LOGGER.info("plugin shut down!");
    }
}
