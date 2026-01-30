package com.seekho.anime.repository

import com.seekho.anime.model.AnimeCharacterItem
import com.seekho.anime.model.AnimeSeriesList
import com.seekho.anime.model.ApiResult

interface AnimeDataRepository {

    suspend fun getAnimeSeriesData(
        page: Int,
        limit: Int
    ): Result<ApiResult<ArrayList<AnimeSeriesList>>>

    suspend fun getAnimeDetails(animeId: Int): Result<AnimeSeriesList>

    suspend fun getAnimeCharacters(animeId: Int): Result<List<AnimeCharacterItem>>

    fun isNetworkAvailable(): Boolean
}