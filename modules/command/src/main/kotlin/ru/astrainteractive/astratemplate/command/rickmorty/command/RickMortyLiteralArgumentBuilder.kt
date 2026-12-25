package ru.astrainteractive.astratemplate.command.rickmorty.command

import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.command.api.brigadier.sender.KCommandSender
import ru.astrainteractive.astratemplate.command.api.CommandErrorHandler
import ru.astrainteractive.astratemplate.command.rickmorty.api.CharacterFetcher
import ru.astrainteractive.astratemplate.core.plugin.model.PluginTranslation
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import kotlin.random.Random

internal class RickMortyLiteralArgumentBuilder(
    private val scope: CoroutineScope,
    private val characterFetcher: CharacterFetcher,
    private val multiplatformCommand: MultiplatformCommand,
    private val errorHandler: CommandErrorHandler,
    translationKrate: CachedKrate<PluginTranslation>
) {
    private val translation by translationKrate

    private fun send(sender: KCommandSender, number: Int) {
        scope.launch {
            characterFetcher.fetchRandomCharacter(number)
                .onSuccess { character ->
                    sender.sendMessage(translation.rickMorty.success(character.toString()))
                }
                .onFailure { t ->
                    sender.sendMessage(translation.rickMorty.failure(t.message.orEmpty()))
                }
        }
    }

    @Suppress("MagicNumber")
    fun build(): LiteralArgumentBuilder<*> {
        return with(multiplatformCommand) {
            command("rickandmorty") {
                literal("random") {
                    runs(errorHandler::onFailure) { ctx ->
                        send(ctx.getSender(), Random.nextInt(0, 100))
                    }
                }
                literal("specific") {
                    argument(
                        "number",
                        IntegerArgumentType.integer()
                    ) { numberArg ->
                        runs(errorHandler::onFailure) { ctx ->
                            send(ctx.getSender(), ctx.requireArgument(numberArg))
                        }
                    }
                }
            }
        }
    }
}
