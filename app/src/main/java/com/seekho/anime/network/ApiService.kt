package com.seekho.anime.network

import com.seekho.anime.model.AnimeCharactersResponse
import com.seekho.anime.model.AnimeSeriesList
import com.seekho.anime.model.ApiResult
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @GET("top/anime")
    suspend fun getAnimeSeries(
        @Query("page") page: Int,
        @Query("limit") limit: Int
    ): ApiResult<ArrayList<AnimeSeriesList>>

    @GET("anime/{anime_id}")
    suspend fun getAnimeDetails(@Path("anime_id") id: Int): ApiResult<AnimeSeriesList>

    @GET("anime/{anime_id}/characters")
    suspend fun getAnimeCharacters(@Path("anime_id") id: Int): AnimeCharactersResponse
}