package com.seekho.anime.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import com.seekho.anime.data.local.dao.AnimeDao
import com.seekho.anime.data.local.entity.AnimeCacheEntity

@Database(entities = [AnimeCacheEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : androidx.room.RoomDatabase() {
    abstract fun animeDao(): AnimeDao

    companion object {
        private const val DB_NAME = "seekho_anime.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                ).build().also { INSTANCE = it }
            }
        }
    }
}
