package info.xcharlottex.playerlisthud;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PagesTest {

    @Test
    void countsPages() {
        assertEquals(1, Pages.count(0, 45));
        assertEquals(1, Pages.count(45, 45));
        assertEquals(2, Pages.count(46, 45));
    }

    @Test
    void keepsPageInRange() {
        assertEquals(0, Pages.clamp(-1, 100, 45));
        assertEquals(2, Pages.clamp(9, 100, 45));
        assertEquals(0, Pages.clamp(3, 0, 45));
    }

    @Test
    void slicesPages() {
        List<Integer> items = IntStream.range(0, 50).boxed().toList();
        assertEquals(45, Pages.slice(items, 0, 45).size());
        assertEquals(List.of(45, 46, 47, 48, 49), Pages.slice(items, 1, 45));
        assertTrue(Pages.slice(List.of(), 0, 45).isEmpty());
    }

    @Test
    void searchIgnoresCapitals() {
        assertTrue(Pages.matches("xCh4rL0ttEx", "CH4R"));
        assertTrue(Pages.matches("xCh4rL0ttEx", " "));
        assertFalse(Pages.matches("xCh4rL0ttEx", "steve"));
    }

    @Test
    void countsOnePlayerProperly() {
        assertEquals("0 players", Pages.players(0));
        assertEquals("1 player", Pages.players(1));
        assertEquals("37 players", Pages.players(37));
    }

    @Test
    void pingBarsMatchTheGame() {
        assertEquals(5, Ping.bars(0));
        assertEquals(4, Ping.bars(150));
        assertEquals(3, Ping.bars(300));
        assertEquals(2, Ping.bars(600));
        assertEquals(1, Ping.bars(1000));
        assertEquals(0, Ping.bars(-1));
    }
}
