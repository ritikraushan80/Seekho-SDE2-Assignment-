package com.seekho.anime.repository

import com.seekho.anime.data.local.AnimeLocalDataSource
import com.seekho.anime.model.AnimeCharacterItem
import com.seekho.anime.model.AnimeSeriesList
import com.seekho.anime.network.ConnectivityMonitor
import com.seekho.anime.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

class AnimeRepositoryImpl @Inject constructor(
    private val local: AnimeLocalDataSource, private val connectivity: ConnectivityMonitor
) : AnimeDataRepository {

    private val api = NetworkModule.apiService

    override suspend fun getAnimeSeriesData(
        page: Int, limit: Int
    ): Result<com.seekho.anime.model.ApiResult<ArrayList<AnimeSeriesList>>> =
        withContext(Dispatchers.IO) {
            if (connectivity.isConnected) {
                try {
                    val response = api.getAnimeSeries(page, limit)
                    local.saveTopAnimeList(response.data)
                    Result.success(response)
                } catch (e: Exception) {
                    val cached = local.getTopAnimeList()
                    if (cached != null) {
                        Result.success(
                            com.seekho.anime.model.ApiResult(
                                data = cached, pagination = null
                            )
                        )
                    } else {
                        Result.failure(e)
                    }
                }
            } else {
                val cached = local.getTopAnimeList()
                if (cached != null) {
                    Result.success(
                        com.seekho.anime.model.ApiResult(
                            data = cached, pagination = null
                        )
                    )
                } else {
                    Result.failure(IOException("No network and no cached data"))
                }
            }
        }

    override suspend fun getAnimeDetails(animeId: Int): Result<AnimeSeriesList> =
        withContext(Dispatchers.IO) {
            if (connectivity.isConnected) {
                try {
                    val response = api.getAnimeDetails(animeId)
                    val detail = response.data
                    local.saveAnimeDetail(detail)
                    Result.success(detail)
                } catch (e: Exception) {
                    val cached = local.getAnimeDetail(animeId)
                    if (cached != null) Result.success(cached)
                    else Result.failure(e)
                }
            } else {
                val cached = local.getAnimeDetail(animeId)
                if (cached != null) Result.success(cached)
                else Result.failure(IOException("No network and no cached data"))
            }
        }

    override suspend fun getAnimeCharacters(animeId: Int): Result<List<AnimeCharacterItem>> =
        withContext(Dispatchers.IO) {
            if (connectivity.isConnected) {
                try {
                    val response = api.getAnimeCharacters(animeId)
                    val list = response.data
                    local.saveAnimeCharacters(animeId, list)
                    Result.success(list)
                } catch (e: Exception) {
                    val cached = local.getAnimeCharacters(animeId)
                    if (!cached.isNullOrEmpty()) Result.success(cached)
                    else Result.failure(e)
                }
            } else {
                val cached = local.getAnimeCharacters(animeId)
                if (!cached.isNullOrEmpty()) Result.success(cached)
                else Result.failure(IOException("No network and no cached character data"))
            }
        }

    override fun isNetworkAvailable(): Boolean = connectivity.isConnected
}
