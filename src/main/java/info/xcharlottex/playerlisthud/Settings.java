package info.xcharlottex.playerlisthud;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/** Everything read from config.yml. */
record Settings(Component serverName, long updateTicks, String header, String footer, boolean sortByPing, List<Rank> ranks) {

    static final String RANK_PERMISSION = "playerlisthud.rank.";

    record Rank(String permission, Component prefix) {
    }

    static Settings from(FileConfiguration config) {
        List<Rank> ranks = new ArrayList<>();
        ConfigurationSection section = config.getConfigurationSection("ranks");
        if (section != null) {
            for (String name : section.getKeys(false)) {
                Component prefix = MiniMessage.miniMessage().deserialize(section.getString(name, ""));
                ranks.add(new Rank(RANK_PERMISSION + name, prefix));
            }
        }
        return new Settings(
                coloured(config.getString("server-name", "My Server")),
                Math.max(1, config.getInt("update-seconds", 2)) * 20L,
                String.join("<newline>", config.getStringList("header")),
                String.join("<newline>", config.getStringList("footer")),
                "ping".equalsIgnoreCase(config.getString("sort")),
                List.copyOf(ranks));
    }

    /** Reads colours like <red> or <#c084fc>. Old § codes still work. */
    static Component coloured(String text) {
        if (text.indexOf('§') >= 0) return LegacyComponentSerializer.legacySection().deserialize(text);
        return MiniMessage.miniMessage().deserialize(text);
    }

    /** 0 is the top rank, players without one come after the last. */
    int rankOf(Player player) {
        for (int i = 0; i < ranks.size(); i++) {
            if (player.hasPermission(ranks.get(i).permission())) return i;
        }
        return ranks.size();
    }

    Component nameOf(Player player) {
        int rank = rankOf(player);
        Component name = Component.text(player.getName());
        return rank < ranks.size() ? Component.textOfChildren(ranks.get(rank).prefix(), name) : name;
    }
}
