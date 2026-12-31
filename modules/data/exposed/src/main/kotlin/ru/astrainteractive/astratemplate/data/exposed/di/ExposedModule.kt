package ru.astrainteractive.astratemplate.data.exposed.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.sync.Mutex
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.TransactionManager
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astratemplate.core.plugin.model.PluginConfiguration
import ru.astrainteractive.astratemplate.data.dao.user.api.UserRepository
import ru.astrainteractive.astratemplate.data.exposed.user.ExposedUserRepository
import ru.astrainteractive.astratemplate.data.exposed.user.table.UserRatingTable
import ru.astrainteractive.astratemplate.data.exposed.user.table.UserTable
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.klibs.mikro.exposed.model.DatabaseConfiguration
import ru.astrainteractive.klibs.mikro.exposed.util.connectAsFlow
import java.sql.Connection
import kotlin.time.Duration.Companion.seconds

class ExposedModule(
    configFlow: Flow<PluginConfiguration>,
    ioScope: CoroutineScope
) : Logger by JUtiltLogger("AstraTemplate-ExposedModule") {
    private val mutex = Mutex()

    private val databaseFlow: Flow<Database> = configFlow
        .map(::databaseConfiguration)
        .connectAsFlow(mutex)
        .onEach { database ->
            TransactionManager.managerFor(database).defaultIsolationLevel = Connection.TRANSACTION_SERIALIZABLE
            transaction(database) {
                SchemaUtils.create(UserRatingTable, UserTable)
            }
        }
        .retryWhen { t, _ ->
            error(t) { "Could not open the database, retrying" }
            delay(5.seconds)
            true
        }
        .shareIn(
            scope = ioScope,
            started = SharingStarted.Eagerly,
            replay = 1
        )

    val userRepository: UserRepository = ExposedUserRepository(databaseFlow = databaseFlow, mutex = mutex)

    val lifecycle: Lifecycle by lazy {
        Lifecycle.Lambda()
    }

    private fun databaseConfiguration(config: PluginConfiguration): DatabaseConfiguration {
        return config.database
    }
}
