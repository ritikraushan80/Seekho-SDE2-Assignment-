package com.seekho.anime.ui

import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.seekho.anime.R
import com.seekho.anime.core.base.BaseFragment
import com.seekho.anime.core.constants.UiConfig
import com.seekho.anime.databinding.FragmentAnimeSeriesDetailsBinding
import com.seekho.anime.model.AnimeCharacterItem
import com.seekho.anime.model.AnimeSeriesList
import com.seekho.anime.model.Genres
import com.seekho.anime.model.NetworkState
import com.seekho.anime.ui.adapter.CharactersAdapter
import com.seekho.anime.ui.adapter.GenresAdapter
import java.text.SimpleDateFormat
import java.util.Locale

class AnimeSeriesDetailsFragment : BaseFragment() {
    private lateinit var _binding: FragmentAnimeSeriesDetailsBinding
    private val binding get() = _binding
    private val args: AnimeSeriesDetailsFragmentArgs by navArgs()
    private var isExpanded = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnimeSeriesDetailsBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.backBtn.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        val animeId = args.animeId

        animeViewModel.getAnimeDetails(animeId)
        animeViewModel.getAnimeCharacters(animeId)

        animeViewModel.animeDetails.observe(viewLifecycleOwner, ::onGettingAnimeDetails)
        animeViewModel.animeCharacters.observe(viewLifecycleOwner, ::onGettingCharacters)
    }

    private fun onGettingAnimeDetails(state: NetworkState<AnimeSeriesList>?) {
        if (state is NetworkState.Loading) {
            binding.loader.visibility = View.VISIBLE
            binding.scrollview.visibility = View.GONE
            binding.offlineErrorLayout.visibility = View.GONE
            return
        }
        when (state) {
            is NetworkState.Success -> {
                binding.loader.visibility = View.GONE
                binding.offlineErrorLayout.visibility = View.GONE
                binding.scrollview.visibility = View.VISIBLE
                state.data?.let { bindDetail(it) }
            }

            is NetworkState.Error -> {
                binding.loader.visibility = View.GONE
                val isOffline = animeViewModel.isOnline.value == false
                if (isOffline) {
                    binding.scrollview.visibility = View.GONE
                    binding.offlineErrorLayout.visibility = View.VISIBLE
                } else {
                    binding.scrollview.visibility = View.GONE
                    binding.offlineErrorLayout.visibility = View.VISIBLE
                }
                Log.e("DetailsFragment", state.message.toString())
                state.message?.let { showToast(it) }
            }

            else -> {
                binding.loader.visibility = View.GONE
                val isOffline = animeViewModel.isOnline.value == false
                if (isOffline) {
                    binding.scrollview.visibility = View.GONE
                    binding.offlineErrorLayout.visibility = View.VISIBLE
                } else {
                    binding.offlineErrorLayout.visibility = View.GONE
                    showToast("Error occurred")
                }
            }
        }
    }

    private fun onGettingCharacters(state: NetworkState<List<AnimeCharacterItem>>?) {
        when (state) {
            is NetworkState.Success -> {
                binding.castLabel.visibility =
                    if (state.data.isNullOrEmpty()) View.GONE else View.VISIBLE
                binding.charactersRecyclerview.visibility =
                    if (state.data.isNullOrEmpty()) View.GONE else View.VISIBLE
                state.data?.let { list ->
                    binding.charactersRecyclerview.layoutManager =
                        LinearLayoutManager(requireContext())
                    binding.charactersRecyclerview.adapter = CharactersAdapter(list)
                }
            }

            is NetworkState.Error -> {
                binding.castLabel.visibility = View.GONE
                binding.charactersRecyclerview.visibility = View.GONE
            }

            else -> {}
        }
    }

    private fun bindDetail(it: AnimeSeriesList) {
        if (it.trailer?.youtubeId != null) {
            binding.videoPlayer.visibility = View.VISIBLE
            binding.imgBanner.visibility = View.GONE
            binding.videoPlayer.settings.javaScriptEnabled = true
            binding.videoPlayer.settings.domStorageEnabled = true
            binding.videoPlayer.loadUrl(it.trailer?.embedUrl ?: "")
        } else {
            binding.videoPlayer.visibility = View.GONE
            binding.imgBanner.visibility = View.VISIBLE
            val imageUrl = if (UiConfig.SHOW_IMAGES) it.images?.jpg?.largeImageUrl else null
            binding.imgBanner.load(imageUrl) {
                crossfade(true)
                placeholder(R.drawable.logo)
                error(R.drawable.logo)
            }
        }

        binding.title.text = it.title ?: "N/A"
        setupDescription(it.synopsis ?: "N/A")
        genresList(it.genres ?: ArrayList())

        if (it.broadcast?.day != null) {
            binding.castCardView.visibility = View.VISIBLE
            binding.brdLogo.visibility = View.VISIBLE
            binding.day.text = "Day: ${it.broadcast?.day ?: "N/A"}"
            binding.time.text = "Time: ${convertTo12HourFormat(it.broadcast?.time ?: "N/A")}"
            binding.timezone.text = "Timezone: ${it.broadcast?.timezone ?: "N/A"}"
            binding.broadcastString.text = it.broadcast?.string ?: "N/A"
        } else {
            binding.castCardView.visibility = View.GONE
            binding.brdLogo.visibility = View.GONE
        }

        binding.episode.text = "Episodes: ${it.episodes ?: "N/A"}"
        binding.rating.text = "MAL Score: ${it.score ?: "N/A"} | Rating: ${it.rating ?: "N/A"}"
    }

    private fun genresList(data: ArrayList<Genres>) {
        binding.genresRecyclerview.layoutManager = LinearLayoutManager(requireContext())
        binding.genresRecyclerview.adapter = GenresAdapter(data)
    }

    private fun setupDescription(synopsis: String?) {
        val descriptionText = synopsis ?: ""
        binding.description.text = descriptionText
        binding.description.post {
            if (binding.description.lineCount > 3) {
                binding.expandText.visibility = View.VISIBLE
                binding.description.maxLines = 3
                binding.description.ellipsize = TextUtils.TruncateAt.END
            } else {
                binding.expandText.visibility = View.GONE
            }
        }
        binding.expandText.setOnClickListener {
            isExpanded = !isExpanded
            if (isExpanded) {
                binding.description.maxLines = Integer.MAX_VALUE
                binding.description.ellipsize = null
                binding.expandText.text = "See less.."
            } else {
                binding.description.maxLines = 3
                binding.description.ellipsize = TextUtils.TruncateAt.END
                binding.expandText.text = "See more.."
            }
        }
    }

    private fun convertTo12HourFormat(time24: String): String {
        return try {
            val hour24 = SimpleDateFormat("HH:mm", Locale.getDefault())
            val hour12 = SimpleDateFormat("hh:mm a", Locale.getDefault())
            val date = hour24.parse(time24)
            if (date != null) hour12.format(date) else time24
        } catch (e: Exception) {
            time24
        }
    }
}
