package ru.astrainteractive.astratemplate.gui.bukkit.router

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.astrainteractive.astralibs.server.player.BukkitOnlineKPlayer
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astratemplate.gui.api.router.api.Router
import ru.astrainteractive.astratemplate.gui.bukkit.sample.gui.SampleGUI
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class BukkitRouter(
    private val ioScope: CoroutineScope,
    private val dispatchers: KotlinDispatchers,
    private val sampleGuiFactory: SampleGUI.Factory
) : Router, Logger by JUtiltLogger("Router") {
    override fun open(player: OnlineKPlayer, route: Router.Route) {
        ioScope.launch {
            val bukkitPlayer = player.tryCast<BukkitOnlineKPlayer>()?.instance
            if (bukkitPlayer == null) {
                error { "#open Could not cast OnlineKPlayer to BukkitOnlineKPlayer" }
                return@launch
            }
            val inventory = when (route) {
                Router.Route.Sample -> sampleGuiFactory.invoke(player.locale).inventory
            }
            withContext(dispatchers.Main) { bukkitPlayer.openInventory(inventory) }
        }
    }
}
