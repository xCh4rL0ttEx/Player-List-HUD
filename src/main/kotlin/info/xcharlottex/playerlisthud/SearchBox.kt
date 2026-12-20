package info.xcharlottex.playerlisthud

import io.papermc.paper.dialog.Dialog
import io.papermc.paper.registry.data.dialog.ActionButton
import io.papermc.paper.registry.data.dialog.DialogBase
import io.papermc.paper.registry.data.dialog.action.DialogAction
import io.papermc.paper.registry.data.dialog.input.DialogInput
import io.papermc.paper.registry.data.dialog.type.DialogType
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickCallback
import org.bukkit.Bukkit
import org.bukkit.entity.Player

/** A text box for typing a gamertag. */
@Suppress("UnstableApiUsage")
internal object SearchBox {

    private const val KEY = "gamertag"

    fun open(plugin: PlayerListHud, player: Player, current: String) {
        val search = DialogAction.customClick({ answer, _ ->
            val text = answer.getText(KEY) ?: ""
            Bukkit.getScheduler().runTask(plugin, Runnable {
                if (player.isOnline) plugin.openMenu(player, text)
            })
        }, ClickCallback.Options.builder().build())

        val base = DialogBase.builder(Component.text("Search for a player"))
            .inputs(listOf(DialogInput.text(KEY, Component.text("Gamertag")).initial(current).maxLength(16).build()))
            .build()

        player.closeInventory()
        player.showDialog(Dialog.create { dialog ->
            dialog.empty()
                .base(base)
                .type(DialogType.confirmation(
                    ActionButton.builder(Component.text("Search")).action(search).build(),
                    ActionButton.builder(Component.text("Cancel")).build()))
        })
    }
}
