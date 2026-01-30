package com.seekho.anime.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.seekho.anime.core.base.BaseFragment
import com.seekho.anime.core.constants.StringConstants.NO_INTERNET
import com.seekho.anime.core.constants.StringConstants.OFFLINE_MESSAGE
import com.seekho.anime.core.constants.StringConstants.RETRY
import com.seekho.anime.databinding.FragmentHomeBinding
import com.seekho.anime.model.AnimeSeriesList
import com.seekho.anime.model.NetworkState
import com.seekho.anime.ui.adapter.AnimeSeriesAdapter

class HomeFragment : BaseFragment() {
    private lateinit var _binding: FragmentHomeBinding
    private val binding get() = _binding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        animeViewModel.refreshConnectionStatus()

        /**----- Network Observer --------*/
        animeViewModel.isOnline.observe(viewLifecycleOwner) { online ->
            val showOffline = !online
            binding.offlineBanner.visibility = if (showOffline) View.VISIBLE else View.GONE

            if (online && animeViewModel.animeSeries.value !is NetworkState.Success<*>) {
                animeViewModel.loadFirstPage(limit = 10)
            }
        }

        if (animeViewModel.animeSeries.value !is NetworkState.Success<*>) {
            animeViewModel.loadFirstPage(limit = 10)
        }
        animeViewModel.animeSeries.observe(viewLifecycleOwner, ::onGettingAnimeSeriesList)

        /**------ Swipe to refresh ------*/
        binding.pullToRefresh.setOnRefreshListener {
            animeViewModel.loadFirstPage(limit = 10)
            animeViewModel.refreshConnectionStatus()

            if (animeViewModel.isOnline.value == false) {
                binding.pullToRefresh.isRefreshing = false
                showToast(OFFLINE_MESSAGE)
            }
        }

        setupPagination()
    }

    private fun onGettingAnimeSeriesList(state: NetworkState<ArrayList<AnimeSeriesList>>?) {

        when (state) {

            is NetworkState.Loading -> {
                binding.loader.visibility = View.VISIBLE
                binding.recyclerView.visibility = View.GONE
                binding.pullToRefresh.isRefreshing = false
            }

            is NetworkState.Success -> {
                binding.loader.visibility = View.GONE
                binding.recyclerView.visibility = View.VISIBLE

                state.data?.let {
                    animeSeriesList(it)
                }
            }

            is NetworkState.Error -> {
                binding.loader.visibility = View.GONE
                binding.recyclerView.visibility = View.GONE

                if (animeViewModel.isOnline.value == false) {
                    showToast(NO_INTERNET)
                } else {
                    showToast(state.message ?: "")
                }
            }

            is NetworkState.Failure -> {
                binding.loader.visibility = View.GONE
                binding.recyclerView.visibility = View.GONE

                showToast(RETRY)
            }

            else -> {
                binding.loader.visibility = View.GONE
            }
        }
    }

    private fun animeSeriesList(data: ArrayList<AnimeSeriesList>) {
        binding.recyclerView.layoutManager as? LinearLayoutManager ?: LinearLayoutManager(
            requireContext()
        ).also {
            binding.recyclerView.layoutManager = it
        }
        val adapter = AnimeSeriesAdapter(data) { animeItem ->
            if (isAdded && activity != null) {
                val action = HomeFragmentDirections.actionHomeFragmentToAnimeSeriesDetailsFragment(
                    animeId = animeItem.malId ?: 0, title = animeItem.title ?: ""
                )
                requireView().findNavController().navigate(action)
            }
        }
        binding.recyclerView.adapter = adapter
    }

    /**----- Scroll pagination using ViewModel paging state. ------*/
    private fun setupPagination() {
        val layoutManager =
            binding.recyclerView.layoutManager as? LinearLayoutManager ?: LinearLayoutManager(
                requireContext()
            ).also {
                binding.recyclerView.layoutManager = it
            }

        binding.recyclerView.addOnScrollListener(object :
            androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
            override fun onScrolled(
                recyclerView: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int
            ) {
                super.onScrolled(recyclerView, dx, dy)
                if (dy <= 0) return

                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                /**----- Load next page ------*/
                if (firstVisibleItemPosition + visibleItemCount >= totalItemCount - 3) {
                    animeViewModel.loadNextPage(limit = 10)
                }
            }
        })
    }
}