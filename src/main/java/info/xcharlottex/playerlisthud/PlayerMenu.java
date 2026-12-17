package info.xcharlottex.playerlisthud;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.List;

/** The /players menu, with a head for each player. */
final class PlayerMenu implements InventoryHolder {

    private static final int PER_PAGE = 45;
    private static final int BACK = 45;
    private static final int SEARCH = 48;
    private static final int INFO = 49;
    private static final int CLEAR = 50;
    private static final int NEXT = 53;

    private final PlayerListHud plugin;
    private final Player viewer;
    private final Inventory inventory;
    private String search;
    private int page;

    PlayerMenu(PlayerListHud plugin, Player viewer, String search) {
        this.plugin = plugin;
        this.viewer = viewer;
        this.search = search;
        this.inventory = Bukkit.createInventory(this, PER_PAGE + 9, Component.text(plugin.settings().serverName()));
        fill();
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    void fill() {
        Settings settings = plugin.settings();
        List<Player> found = TabList.visibleTo(viewer, settings).stream()
                .filter(player -> Pages.matches(player.getName(), search))
                .toList();
        page = Pages.clamp(page, found.size(), PER_PAGE);
        int pages = Pages.count(found.size(), PER_PAGE);

        List<Player> shown = Pages.slice(found, page, PER_PAGE);
        for (int slot = 0; slot < PER_PAGE; slot++) {
            inventory.setItem(slot, slot < shown.size() ? head(settings, shown.get(slot)) : null);
        }

        for (int slot = PER_PAGE; slot < inventory.getSize(); slot++) {
            inventory.setItem(slot, item(Material.GRAY_STAINED_GLASS_PANE, Component.empty()));
        }
        if (page > 0) inventory.setItem(BACK, item(Material.ARROW, white("Previous page")));
        if (page < pages - 1) inventory.setItem(NEXT, item(Material.ARROW, white("Next page")));
        inventory.setItem(SEARCH, item(Material.COMPASS, white("Search for a player")));
        inventory.setItem(INFO, item(Material.PAPER,
                white(found.size() + (found.size() == 1 ? " player" : " players")),
                gray("Page " + (page + 1) + " of " + pages)));
        if (!search.isBlank()) {
            inventory.setItem(CLEAR, item(Material.BARRIER, white("Clear search"), gray("Showing: " + search)));
        }
    }

    void click(int slot) {
        switch (slot) {
            case BACK -> page--;
            case NEXT -> page++;
            case CLEAR -> search = "";
            case SEARCH -> {
                SearchBox.open(plugin, viewer, search);
                return;
            }
            default -> {
                return;
            }
        }
        fill();
    }

    private static ItemStack head(Settings settings, Player player) {
        ItemStack item = item(Material.PLAYER_HEAD, settings.nameOf(player).colorIfAbsent(NamedTextColor.WHITE), Ping.withBars(player.getPing()));
        item.editMeta(SkullMeta.class, meta -> meta.setOwningPlayer(player));
        return item;
    }

    private static ItemStack item(Material material, Component name, Component... lore) {
        ItemStack item = ItemStack.of(material);
        item.editMeta(meta -> {
            meta.displayName(plain(name));
            meta.lore(List.of(lore).stream().map(PlayerMenu::plain).toList());
            if (name.equals(Component.empty())) meta.setHideTooltip(true);
        });
        return item;
    }

    /** Item text is slanted unless you turn it off. */
    private static Component plain(Component text) {
        return text.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    private static Component white(String text) {
        return Component.text(text, NamedTextColor.WHITE);
    }

    private static Component gray(String text) {
        return Component.text(text, NamedTextColor.GRAY);
    }
}
