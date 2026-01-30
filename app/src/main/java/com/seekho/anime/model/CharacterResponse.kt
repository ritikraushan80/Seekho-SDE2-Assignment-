package com.seekho.anime.model

import com.google.gson.annotations.SerializedName


data class AnimeCharactersResponse(
    @SerializedName("data") val data: List<AnimeCharacterItem> = emptyList()
)

data class AnimeCharacterItem(
    @SerializedName("character") val character: CharacterInfo? = null,
    @SerializedName("role") val role: String? = null,
    @SerializedName("voice_actors") val voiceActors: List<VoiceActor> = emptyList()
)

data class CharacterInfo(
    @SerializedName("mal_id") val malId: Int? = null,
    @SerializedName("url") val url: String? = null,
    @SerializedName("images") val images: CharacterImages? = null,
    @SerializedName("name") val name: String? = null
)

data class CharacterImages(
    @SerializedName("jpg") val jpg: CharacterJpg? = null,
    @SerializedName("webp") val webp: CharacterWebp? = null
)

data class CharacterJpg(
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("small_image_url") val smallImageUrl: String? = null
)

data class CharacterWebp(
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("small_image_url") val smallImageUrl: String? = null
)

data class VoiceActor(
    @SerializedName("person") val person: VoiceActorPerson? = null,
    @SerializedName("language") val language: String? = null
)

data class VoiceActorPerson(
    @SerializedName("mal_id") val malId: Int? = null,
    @SerializedName("url") val url: String? = null,
    @SerializedName("images") val images: VoiceActorImages? = null,
    @SerializedName("name") val name: String? = null
)

data class VoiceActorImages(
    @SerializedName("jpg") val jpg: VoiceActorJpg? = null
)

data class VoiceActorJpg(
    @SerializedName("image_url") val imageUrl: String? = null
)
