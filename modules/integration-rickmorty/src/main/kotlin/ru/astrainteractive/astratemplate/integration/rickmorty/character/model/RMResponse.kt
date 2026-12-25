package ru.astrainteractive.astratemplate.integration.rickmorty.character.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RMResponse(
    @SerialName("name")
    val name: String,
    @SerialName("status")
    val status: String,
    @SerialName("species")
    val species: String,
    @SerialName("gender")
    val gender: String,
)
