package my.antekes1.schowek.commands;

import my.antekes1.schowek.Schowek;
import my.antekes1.schowek.listeners.FightListener;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SchowekCommand implements CommandExecutor {

    private final Schowek plugin;

    public SchowekCommand(Schowek plugin) {
        this.plugin = plugin;
    }

    private int getFreeSpaceForItem(Player player, ItemStack item) {
        if (item == null) return 0;

        PlayerInventory inv = player.getInventory();
        int amount = item.getAmount();
        int maxStack = item.getMaxStackSize();
        int totalFit = 0;

        // Sprawdzamy istniejące stosy tego samego typu
        for (ItemStack invItem : inv.getContents()) {
            if (invItem == null) continue;
            if (invItem.isSimilar(item)) {
                int free = maxStack - invItem.getAmount();
                int toAdd = Math.min(amount, free);
                amount -= toAdd;
                totalFit += toAdd;
                if (amount <= 0) break;
            }
        }

        // Pozostałą ilość próbujemy włożyć w nowe sloty
        if (amount > 0) {
            int emptySlots = 0;
            for (ItemStack slot : inv.getContents()) {
                if (slot == null) emptySlots++;
            }
            int canFit = Math.min(amount, emptySlots * maxStack);
            totalFit += canFit;
        }

        return totalFit;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Tylko gracze mogą używać tej komendy!");
            return true;
        }

        FightListener fightListener = plugin.getFightListener();

        if (fightListener.isInCombat(player)) {
            player.sendMessage("&4[!] Jesteś w walce!");
        } else {
            PlayerInventory inv = player.getInventory();
            ItemStack[] items = inv.getContents();
            File dataFile = new File(getDataFolder(), "schowek_content.yml");
            FileConfiguration dataConfig = YamlConfiguration.loadConfiguration(dataFile);

            UUID uuid = player.getUniqueId();
            String path = uuid.toString();

            if (dataConfig.isConfigurationSection(path)) {
                ConfigurationSection section = dataConfig.getConfigurationSection(path);
                materials_list.forEach((key, value, material) -> {
                Material materiall = Material.valueOf(material);
                int amount = section.getInt(materiall);

                int fitAmount = getFreeSpaceForItems(player, material);

                if ( amount <= fitAmount ) {
                    // info for user
                    ItemsStack itemtoadd = new ItemStack(material, amount);
                    inv.addItem(itemtoadd);
                    player.updateInventory();
                    p1.sendMessage("&2&l[+] added &r&7 " + amount + " " + value);
                } else {
                    //add
                    ItemsStack itemtoadd = new ItemStack(material, fitAmount);
                    inv.addItem(itemtoadd);
                    player.updateInventory();
                    p1.sendMessage("&1&l[+] added &r&7 " + fitAmount + " " + value + " remaining " + amount - fitAmount);
                }
                });
            }

        }

        return true;
    }
}