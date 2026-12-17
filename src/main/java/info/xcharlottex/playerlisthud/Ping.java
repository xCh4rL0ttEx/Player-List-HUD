package info.xcharlottex.playerlisthud;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

/** Ping as text and bars, using the same steps as the bars in the Tab list. */
final class Ping {

    private Ping() {
    }

    static int bars(int ping) {
        if (ping < 0) return 0;
        if (ping < 150) return 5;
        if (ping < 300) return 4;
        if (ping < 600) return 3;
        if (ping < 1000) return 2;
        return 1;
    }

    static NamedTextColor colour(int ping) {
        int bars = bars(ping);
        if (bars >= 4) return NamedTextColor.GREEN;
        return bars == 3 ? NamedTextColor.YELLOW : NamedTextColor.RED;
    }

    static Component text(int ping) {
        return Component.text(Math.max(0, ping) + " ms", colour(ping));
    }

    static Component withBars(int ping) {
        int bars = bars(ping);
        return Component.text("|".repeat(bars), colour(ping))
                .append(Component.text("|".repeat(5 - bars), NamedTextColor.DARK_GRAY))
                .append(Component.space())
                .append(text(ping));
    }
}
