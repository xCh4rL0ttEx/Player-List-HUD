package info.xcharlottex.playerlisthud;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;

public final class PlayerListHud extends JavaPlugin implements Listener {

    /** Longest name Minecraft allows. */
    private static final int MAX_SEARCH = 16;

    private Settings settings;
    private BukkitTask task;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        load();
    }

    @Override
    public void onDisable() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (menuOf(player) != null) player.closeInventory();
        }
        TabList.clear();
    }

    Settings settings() {
        return settings;
    }

    void openMenu(Player player, String search) {
        String text = search.length() > MAX_SEARCH ? search.substring(0, MAX_SEARCH) : search;
        player.openInventory(new PlayerMenu(this, player, text).getInventory());
    }

    private void load() {
        reloadConfig();
        settings = Settings.from(getConfig());
        if (task != null) task.cancel();
        task = Bukkit.getScheduler().runTaskTimer(this, this::update, 1L, settings.updateTicks());
    }

    private void update() {
        TabList.update(settings);
        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerMenu menu = menuOf(player);
            if (menu != null) menu.fill();
        }
    }

    private static PlayerMenu menuOf(Player player) {
        return player.getOpenInventory().getTopInventory().getHolder(false) instanceof PlayerMenu menu ? menu : null;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        TabList.update(settings);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder(false) instanceof PlayerMenu menu)) return;
        event.setCancelled(true);
        int slot = event.getRawSlot();
        // the menu can't be changed safely during the click, so wait a tick
        Bukkit.getScheduler().runTask(this, () -> {
            if (event.getWhoClicked() instanceof Player player && menuOf(player) == menu) menu.click(slot);
        });
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder(false) instanceof PlayerMenu) event.setCancelled(true);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equals("playerlisthud")) {
            if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) return false;
            load();
            sender.sendMessage(Component.text("Player list reloaded", NamedTextColor.GREEN));
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can open the menu", NamedTextColor.RED));
            return true;
        }
        openMenu(player, String.join(" ", args));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) return List.of();
        if (command.getName().equals("playerlisthud")) return List.of("reload");
        // only suggest players the sender can see
        return sender instanceof Player player
                ? TabList.visibleTo(player, settings).stream().map(Player::getName).filter(name -> Pages.matches(name, args[0])).toList()
                : List.of();
    }
}
