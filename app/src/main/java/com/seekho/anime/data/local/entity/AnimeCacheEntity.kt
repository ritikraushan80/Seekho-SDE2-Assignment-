package com.seekho.anime.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "anime_cache")
data class AnimeCacheEntity(
    @PrimaryKey val cacheKey: String,
    val jsonPayload: String,
    val updatedAt: Long = System.currentTimeMillis()
)
