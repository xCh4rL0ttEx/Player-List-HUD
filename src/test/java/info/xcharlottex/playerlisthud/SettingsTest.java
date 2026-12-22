package info.xcharlottex.playerlisthud;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsTest {

    private static final String NAME = "<#2e6f40>Excalibur<white>'<#2e6f40>s <gray>Server";

    private static Component name(String text) {
        YamlConfiguration config = new YamlConfiguration();
        config.set("server-name", text);
        return Settings.from(config).serverName();
    }

    private static String plain(Component text) {
        return PlainTextComponentSerializer.plainText().serialize(text);
    }

    @Test
    void serverNameHasColours() {
        assertEquals("Excalibur's Server", plain(name(NAME)));
        String codes = LegacyComponentSerializer.builder().hexColors().character('&').build().serialize(name(NAME));
        assertTrue(codes.contains("&#2e6f40Excalibur"), codes);
        assertTrue(codes.contains("&7Server"), codes);
    }

    @Test
    void coloursStayOutOfTheRestOfTheHeader() {
        Component header = MiniMessage.miniMessage().deserialize("<white><bold><server></bold><newline><gray>1 player",
                Placeholder.component("server", name(NAME)));
        assertEquals("Excalibur's Server\n1 player", plain(header));
    }

    @Test
    void plainAndOldNamesStillWork() {
        assertEquals(Component.text("My Server"), name("My Server"));
        assertEquals("We <3 Blocks", plain(name("We <3 Blocks")));
        assertEquals("Hi", plain(name("§cHi")));
    }
}
