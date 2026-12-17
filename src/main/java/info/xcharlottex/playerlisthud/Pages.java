package info.xcharlottex.playerlisthud;

import java.util.List;
import java.util.Locale;

/** Page and search maths, kept apart so it can be tested. */
final class Pages {

    private Pages() {
    }

    /** There is always at least one page. */
    static int count(int items, int perPage) {
        return Math.max(1, (items + perPage - 1) / perPage);
    }

    /** Keeps a page number in range, pages start at 0. */
    static int clamp(int page, int items, int perPage) {
        return Math.max(0, Math.min(page, count(items, perPage) - 1));
    }

    static <T> List<T> slice(List<T> items, int page, int perPage) {
        int from = clamp(page, items.size(), perPage) * perPage;
        return items.subList(from, Math.min(from + perPage, items.size()));
    }

    static String players(long count) {
        return count + (count == 1 ? " player" : " players");
    }

    static boolean matches(String name, String search) {
        return name.toLowerCase(Locale.ROOT).contains(search.trim().toLowerCase(Locale.ROOT));
    }
}
