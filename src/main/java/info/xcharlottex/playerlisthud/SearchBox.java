package info.xcharlottex.playerlisthud;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;

/** A text box for typing a gamertag. */
final class SearchBox {

    private static final String KEY = "gamertag";

    private SearchBox() {
    }

    @SuppressWarnings("UnstableApiUsage")
    static void open(PlayerListHud plugin, Player player, String current) {
        DialogAction search = DialogAction.customClick((answer, audience) -> {
            String text = answer.getText(KEY);
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (player.isOnline()) plugin.openMenu(player, text == null ? "" : text);
            });
        }, ClickCallback.Options.builder().build());

        DialogBase base = DialogBase.builder(Component.text("Search for a player"))
                .inputs(List.of(DialogInput.text(KEY, Component.text("Gamertag")).initial(current).maxLength(16).build()))
                .build();

        player.closeInventory();
        player.showDialog(Dialog.create(dialog -> dialog.empty()
                .base(base)
                .type(DialogType.confirmation(
                        ActionButton.builder(Component.text("Search")).action(search).build(),
                        ActionButton.builder(Component.text("Cancel")).build()))));
    }
}
