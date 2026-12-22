package info.xcharlottex.playerlisthud;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** The list you see when holding Tab. */
final class TabList {

    /** Gap between ranks, so ping can never push someone past a higher rank. */
    private static final int RANK_GAP = 100_000;

    private TabList() {
    }

    static void update(Settings settings) {
        Collection<? extends Player> online = Bukkit.getOnlinePlayers();
        for (Player player : online) {
            Component name = settings.nameOf(player);
            if (!name.equals(player.playerListName())) player.playerListName(name);

            int order = orderOf(settings, player);
            if (order != player.getPlayerListOrder()) player.setPlayerListOrder(order);
        }
        for (Player player : online) {
            TagResolver values = values(settings, player);
            player.sendPlayerListHeaderAndFooter(
                    MiniMessage.miniMessage().deserialize(settings.header(), values),
                    MiniMessage.miniMessage().deserialize(settings.footer(), values));
        }
    }

    /** Puts everything back to normal. */
    static void clear() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.playerListName(null);
            player.setPlayerListOrder(0);
            player.sendPlayerListHeaderAndFooter(Component.empty(), Component.empty());
        }
    }

    /** Players this person is allowed to see, so vanished staff stay hidden. */
    static List<Player> visibleTo(Player viewer, Settings settings) {
        Comparator<Player> sort = Comparator.comparingInt(settings::rankOf);
        if (settings.sortByPing()) sort = sort.thenComparingInt(Player::getPing);
        sort = sort.thenComparing(Player::getName, String.CASE_INSENSITIVE_ORDER);
        return Bukkit.getOnlinePlayers().stream()
                .filter(other -> other.equals(viewer) || viewer.canSee(other))
                .map(Player.class::cast)
                .sorted(sort)
                .toList();
    }

    /** Higher numbers show first, the game sorts A to Z when they match. */
    private static int orderOf(Settings settings, Player player) {
        int order = (settings.ranks().size() - settings.rankOf(player)) * RANK_GAP;
        if (settings.sortByPing()) order += RANK_GAP - 1 - Math.clamp(player.getPing(), 0, RANK_GAP - 1);
        return order;
    }

    private static TagResolver values(Settings settings, Player viewer) {
        long online = Bukkit.getOnlinePlayers().stream().filter(p -> p.equals(viewer) || viewer.canSee(p)).count();
        return TagResolver.resolver(
                Placeholder.component("server", settings.serverName()),
                Placeholder.unparsed("players", Pages.players(online)),
                Placeholder.unparsed("online", Long.toString(online)),
                Placeholder.unparsed("max", Integer.toString(Bukkit.getMaxPlayers())),
                Placeholder.unparsed("player", viewer.getName()),
                Placeholder.component("ping", Ping.text(viewer.getPing())),
                Placeholder.component("tps", tps(Bukkit.getTPS()[0])));
    }

    private static Component tps(double tps) {
        NamedTextColor colour = tps >= 18 ? NamedTextColor.GREEN : tps >= 15 ? NamedTextColor.YELLOW : NamedTextColor.RED;
        return Component.text(String.format(Locale.ROOT, "%.1f", Math.min(20, tps)), colour);
    }
}
