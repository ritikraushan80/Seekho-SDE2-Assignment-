package com.seekho.anime.model

import androidx.annotation.Keep
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName


/**
 * Created by Ritik on: 30/01/26
 */

@Keep
data class ApiResult<T>(
    @SerializedName("data") @Expose var data: T,
    @SerializedName("pagination") @Expose var pagination: AnimeSeriesData? = null
)