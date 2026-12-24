package ru.astrainteractive.astratemplate.command.rickmorty.api

fun interface CharacterFetcher {
    suspend fun fetchRandomCharacter(id: Int): Result<Any>
}
