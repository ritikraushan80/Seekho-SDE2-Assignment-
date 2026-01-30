package com.seekho.anime.data.local

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.seekho.anime.data.local.dao.AnimeDao
import com.seekho.anime.data.local.entity.AnimeCacheEntity
import com.seekho.anime.model.AnimeCharacterItem
import com.seekho.anime.model.AnimeSeriesList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AnimeLocalDataSource @Inject constructor(
    private val dao: AnimeDao,
    private val gson: Gson
) {
    private val listType = object : TypeToken<ArrayList<AnimeSeriesList>>() {}.type
    private val charactersType = object : TypeToken<List<AnimeCharacterItem>>() {}.type

    suspend fun getTopAnimeList(): ArrayList<AnimeSeriesList>? = withContext(Dispatchers.IO) {
        dao.getByKey(CACHE_KEY_TOP_LIST)?.jsonPayload?.let { gson.fromJson(it, listType) }
    }

    suspend fun saveTopAnimeList(list: ArrayList<AnimeSeriesList>) = withContext(Dispatchers.IO) {
        dao.insert(AnimeCacheEntity(CACHE_KEY_TOP_LIST, gson.toJson(list)))
    }

    suspend fun getAnimeDetail(malId: Int): AnimeSeriesList? = withContext(Dispatchers.IO) {
        dao.getByKey(detailKey(malId))?.jsonPayload?.let {
            gson.fromJson(it, AnimeSeriesList::class.java)
        }
    }

    suspend fun saveAnimeDetail(item: AnimeSeriesList) = withContext(Dispatchers.IO) {
        item.malId?.let { id ->
            dao.insert(AnimeCacheEntity(detailKey(id), gson.toJson(item)))
        }
    }

    suspend fun getAnimeCharacters(animeId: Int): List<AnimeCharacterItem>? =
        withContext(Dispatchers.IO) {
            dao.getByKey(charactersKey(animeId))?.jsonPayload?.let {
                gson.fromJson(it, charactersType)
            }
        }

    suspend fun saveAnimeCharacters(animeId: Int, list: List<AnimeCharacterItem>) =
        withContext(Dispatchers.IO) {
            dao.insert(AnimeCacheEntity(charactersKey(animeId), gson.toJson(list)))
        }

    private fun detailKey(malId: Int) = "detail_$malId"
    private fun charactersKey(animeId: Int) = "characters_$animeId"

    companion object {
        private const val CACHE_KEY_TOP_LIST = "top_list"
    }
}
