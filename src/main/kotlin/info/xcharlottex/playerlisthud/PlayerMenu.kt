package info.xcharlottex.playerlisthud

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.SkullMeta

/** The /players menu, with a head for each player. */
class PlayerMenu(private val plugin: PlayerListHud, private val viewer: Player, private var search: String) : InventoryHolder {

    private companion object {
        const val PER_PAGE = 45
        const val BACK = 45
        const val SEARCH = 48
        const val INFO = 49
        const val CLEAR = 50
        const val NEXT = 53
    }

    private val inventory: Inventory = Bukkit.createInventory(this, PER_PAGE + 9, Component.text(plugin.settings().serverName()))
    private var page = 0

    init {
        fill()
    }

    override fun getInventory() = inventory

    fun fill() {
        val settings = plugin.settings()
        val found = TabList.visibleTo(viewer, settings).filter { Pages.matches(it.name, search) }
        page = Pages.clamp(page, found.size, PER_PAGE)
        val pages = Pages.count(found.size, PER_PAGE)

        val shown = Pages.slice(found, page, PER_PAGE)
        for (slot in 0 until PER_PAGE) {
            inventory.setItem(slot, shown.getOrNull(slot)?.let { head(settings, it) })
        }

        for (slot in PER_PAGE until inventory.size) {
            inventory.setItem(slot, item(Material.GRAY_STAINED_GLASS_PANE, Component.empty()))
        }
        if (page > 0) inventory.setItem(BACK, item(Material.ARROW, white("Previous page")))
        if (page < pages - 1) inventory.setItem(NEXT, item(Material.ARROW, white("Next page")))
        inventory.setItem(SEARCH, item(Material.COMPASS, white("Search for a player")))
        inventory.setItem(INFO, item(Material.PAPER, white(Pages.players(found.size.toLong())), gray("Page ${page + 1} of $pages")))
        if (search.isNotBlank()) {
            inventory.setItem(CLEAR, item(Material.BARRIER, white("Clear search"), gray("Showing: $search")))
        }
    }

    fun click(slot: Int) {
        when (slot) {
            BACK -> page--
            NEXT -> page++
            CLEAR -> search = ""
            SEARCH -> return SearchBox.open(plugin, viewer, search)
            else -> return
        }
        fill()
    }

    private fun head(settings: Settings, player: Player): ItemStack {
        val item = item(Material.PLAYER_HEAD, settings.nameOf(player).colorIfAbsent(NamedTextColor.WHITE), Ping.withBars(player.ping))
        item.editMeta(SkullMeta::class.java) { it.setOwningPlayer(player) }
        return item
    }

    private fun item(material: Material, name: Component, vararg lore: Component): ItemStack {
        val item = ItemStack.of(material)
        item.editMeta { meta ->
            meta.displayName(plain(name))
            meta.lore(lore.map { plain(it) })
            if (name == Component.empty()) meta.setHideTooltip(true)
        }
        return item
    }

    // item text is slanted unless you turn it off
    private fun plain(text: Component) = text.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE)

    private fun white(text: String) = Component.text(text, NamedTextColor.WHITE)

    private fun gray(text: String) = Component.text(text, NamedTextColor.GRAY)
}
