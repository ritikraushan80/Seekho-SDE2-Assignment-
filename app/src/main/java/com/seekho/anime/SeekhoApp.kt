package com.seekho.anime

import android.app.Application
import dagger.hilt.android.HiltAndroidApp


/**
 * Created by Ritik on: 30/01/26
 */

@HiltAndroidApp
class SeekhoApp : Application() {
    override fun onCreate() {
        super.onCreate()

    }
}