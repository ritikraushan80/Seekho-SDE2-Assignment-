package com.seekho.anime.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seekho.anime.model.AnimeCharacterItem
import com.seekho.anime.model.AnimeSeriesList
import com.seekho.anime.model.NetworkState
import com.seekho.anime.repository.AnimeDataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AnimeViewModel @Inject constructor(private val repository: AnimeDataRepository) :
    ViewModel() {

    private val _animeSeries = MutableLiveData<NetworkState<ArrayList<AnimeSeriesList>>?>()
    val animeSeries: LiveData<NetworkState<ArrayList<AnimeSeriesList>>?> = _animeSeries

    private val _animeDetails = MutableLiveData<NetworkState<AnimeSeriesList>?>()
    val animeDetails: LiveData<NetworkState<AnimeSeriesList>?> = _animeDetails

    private val _animeCharacters = MutableLiveData<NetworkState<List<AnimeCharacterItem>>?>()
    val animeCharacters: LiveData<NetworkState<List<AnimeCharacterItem>>?> = _animeCharacters

    private val _isOnline = MutableLiveData(repository.isNetworkAvailable())
    val isOnline: LiveData<Boolean> = _isOnline


    private var currentPage = 1
    private var hasNextPage = true
    private var isLoadingPage = false
    private val accumulated = arrayListOf<AnimeSeriesList>()

    fun refreshConnectionStatus() {
        _isOnline.value = repository.isNetworkAvailable()
    }

    fun loadFirstPage(limit: Int = 10) {
        currentPage = 1
        hasNextPage = true
        accumulated.clear()
        loadPage(page = currentPage, limit = limit, isFirst = true)
    }

    fun loadNextPage(limit: Int = 10) {
        if (!hasNextPage || isLoadingPage) return
        loadPage(page = currentPage + 1, limit = limit, isFirst = false)
    }

    private fun loadPage(page: Int, limit: Int, isFirst: Boolean) {
        isLoadingPage = true
        if (isFirst) {
            _animeSeries.value = NetworkState.Loading()
        }
        viewModelScope.launch {
            repository.getAnimeSeriesData(page, limit).onSuccess { apiResult ->
                val list = apiResult.data ?: arrayListOf()
                if (isFirst) accumulated.clear()
                accumulated.addAll(list)

                currentPage = apiResult.pagination?.currentPage ?: page
                hasNextPage = apiResult.pagination?.hasNextPage ?: (list.size >= limit)

                _animeSeries.value =
                    NetworkState.Success(ArrayList(accumulated), apiResult.pagination)
                isLoadingPage = false
            }.onFailure { ex ->
                _animeSeries.value = NetworkState.Error(
                    message = ex.message, t = ex
                )
                isLoadingPage = false
            }
        }
    }

    fun getAnimeDetails(id: Int) {
        _animeDetails.value = NetworkState.Loading()
        viewModelScope.launch {
            repository.getAnimeDetails(id).onSuccess { data ->
                _animeDetails.value = NetworkState.Success(data)
            }.onFailure { ex ->
                _animeDetails.value = NetworkState.Error(
                    message = ex.message, t = ex
                )
            }
        }
    }

    fun getAnimeCharacters(animeId: Int) {
        _animeCharacters.value = NetworkState.Loading()
        viewModelScope.launch {
            repository.getAnimeCharacters(animeId).onSuccess { list ->
                _animeCharacters.value = NetworkState.Success(list)
            }.onFailure { ex ->
                _animeCharacters.value = NetworkState.Error(message = ex.message, t = ex)
            }
        }
    }
}
