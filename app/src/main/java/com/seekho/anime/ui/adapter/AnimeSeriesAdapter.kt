package com.seekho.anime.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.seekho.anime.R
import com.seekho.anime.core.constants.UiConfig.SHOW_IMAGES
import com.seekho.anime.databinding.AnimeSeriesItemBinding
import com.seekho.anime.model.AnimeSeriesList


/**
 * Created by Ritik on: 30/01/26
 */

class AnimeSeriesAdapter(
    private val list: ArrayList<AnimeSeriesList>, private val onClick: (AnimeSeriesList) -> Unit
) : RecyclerView.Adapter<AnimeSeriesAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: AnimeSeriesItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            AnimeSeriesItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.binding.title.text = item.title ?: "N/A"
        holder.binding.episodes.text = "Episodes: ${item.episodes ?: "N/A"}"
        holder.binding.rating.text = "MAL Score: ${item.score?.toString() ?: "N/A"}"

        val imageUrl = if (SHOW_IMAGES) item.images?.jpg?.largeImageUrl else null
        holder.binding.imgPoster.load(imageUrl) {
            crossfade(true)
            placeholder(R.drawable.logo)
            error(R.drawable.logo)
        }

        holder.itemView.setOnClickListener {
            onClick(item)
        }
    }
}