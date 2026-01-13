package my.antekes1.schowek.listeners;

import my.antekes1.schowek.Schowek;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.entity.Player;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.Material;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FightListener implements Listener {

    public static Logger LOGGER = LogManager.getLogger("Schowek");

    private final Map<UUID, BossBar> bars = new HashMap<>();
    private final Map<UUID, Integer> timers = new HashMap<>();
    private final Map<UUID, Player> opponents = new HashMap<>();
    private final int COMBAT_TIME = Schowek.getInstance().getConfig().getInt("settings.combat_time");

    @EventHandler
    public void onPlayerDamage(EntityDamageByEntityEvent event) {

        if (!(event.getEntity() instanceof Player victim)) return;
        if (!(event.getDamager() instanceof Player attacker)) return;

        startOrResetCombat(attacker, victim);
        startOrResetCombat(victim, attacker);

    }

    private void removeItems(Player player, Material material, int amount) {
        int remaining = amount;

        for (ItemStack item : player.getInventory().getContents()) {
            if (item == null || item.getType() != material) continue;

            int stackAmount = item.getAmount();

            if (stackAmount <= remaining) {
                remaining -= stackAmount;
                item.setAmount(0);
            } else {
                item.setAmount(stackAmount - remaining);
                remaining = 0;
            }

            if (remaining == 0) break;
        }

        player.updateInventory();
    }


    private int getLimit(String str) {
        return Knockout.getInstance().getConfig().getString("limits."+str);
    }

    public int getQuaniti(Player player, Material material) {
        int total = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == material) {
                total += item.getAmount();
            }
        }
        return total;
    }

    public boolean isInCombat(Player player) {
        return bars.containsKey(player.getUniqueId());
    }

    private void startOrResetCombat(Player p1, Player p2) {
        UUID id = p1.getUniqueId();

        if (bars.containsKey(id)) {
            timers.put(id, COMBAT_TIME);
            opponents.put(id, p2);

            BossBar existingBar = bars.get(id);
            if (existingBar != null && !existingBar.getTitle().contains(p2.getName())) {
                existingBar.setTitle("Walka z: " + p2.getName() + " | " + COMBAT_TIME + "s");
            }
            return;
        }

        BossBar bar = Bukkit.createBossBar(
                "Walka z: " + p2.getName() + " | " + COMBAT_TIME + "s",
                BarColor.RED,
                BarStyle.SOLID
        );

        bar.addPlayer(p1);
        bar.setProgress(1.0);

///////////////////////////////////////////////////////////////////////////////////////////
//        chowanie itemków do schowka /////////////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////

        PlayerInventory inv = player.getInventory();
        ItemStack[] items = inv.getContents();

        File dataFile = new File(getDataFolder(), "schowek_content.yml");
        FileConfiguration dataConfig = YamlConfiguration.loadConfiguration(dataFile);

        materials_list.forEach((key, value, material) -> {
            int quaniti = getQuaniti(p1, material);
            if (quaniti > getLimit(key)) {
                int to_delete = quaniti - getLimit(key);
                removeItems(p1, Material.valueOf(value.toUpperCase()), toDelete);
                if (p1 == null || !p1.isOnline()) {
                    return;
                }
                String path = uuid.toString();
                if (!dataConfig.isConfigurationSection(path)) {
                    dataConfig.createSection(path);
                }
                dataConfig.set(path + "." + material.name(), to_delete)
                // info for user
                p1.sendMessage("&4&l[-] removed &r&7 " + to_delete + " " + value);
            }
        });

///////////////////////////////////////////////////////////////////////////////////////////

        bars.put(id, bar);
        timers.put(id, COMBAT_TIME);
        opponents.put(id, p2);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!timers.containsKey(id)) {
                    cancel();
                    return;
                }

                int time = timers.get(id);

                if (time <= 0) {
                    bar.removeAll();
                    bars.remove(id);
                    timers.remove(id);
                    opponents.remove(id);
                    cancel();
                    return;
                }

                // zmniejszamy licznik
                time--;
                timers.put(id, time);

                // aktualizacja paska
                Player opponent = opponents.get(id);
                double progress = (double) time / COMBAT_TIME;
                bar.setProgress(progress);
                if (opponent != null) {
                    bar.setTitle("Walka z: " + opponent.getName() + " | " + time + "s");
                }
            }
        }.runTaskTimer(Bukkit.getPluginManager().getPlugin("schowek"), 20L, 20L);
    }
}