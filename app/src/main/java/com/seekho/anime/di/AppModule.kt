package com.seekho.anime.di

import android.content.Context
import com.google.gson.Gson
import com.seekho.anime.data.local.AnimeLocalDataSource
import com.seekho.anime.data.local.AppDatabase
import com.seekho.anime.data.local.dao.AnimeDao
import com.seekho.anime.network.ConnectivityMonitor
import com.seekho.anime.network.DefaultConnectivityMonitor
import com.seekho.anime.repository.AnimeDataRepository
import com.seekho.anime.repository.AnimeRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        AppDatabase.getInstance(context)

    @Provides
    @Singleton
    fun provideAnimeDao(db: AppDatabase): AnimeDao = db.animeDao()

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideAnimeLocalDataSource(dao: AnimeDao, gson: Gson): AnimeLocalDataSource =
        AnimeLocalDataSource(dao, gson)

    @Provides
    @Singleton
    fun provideConnectivityMonitor(@ApplicationContext context: Context): ConnectivityMonitor =
        DefaultConnectivityMonitor(context)

    @Provides
    @Singleton
    fun provideAnimeRepository(
        local: AnimeLocalDataSource,
        connectivity: ConnectivityMonitor
    ): AnimeDataRepository = AnimeRepositoryImpl(local, connectivity)
}
