package com.seekho.anime.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.seekho.anime.data.local.entity.AnimeCacheEntity

@Dao
interface AnimeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AnimeCacheEntity)

    @Query("SELECT * FROM anime_cache WHERE cacheKey = :key LIMIT 1")
    suspend fun getByKey(key: String): AnimeCacheEntity?

    @Query("DELETE FROM anime_cache WHERE cacheKey = :key")
    suspend fun deleteByKey(key: String)

    @Query("DELETE FROM anime_cache")
    suspend fun clearAll()
}
