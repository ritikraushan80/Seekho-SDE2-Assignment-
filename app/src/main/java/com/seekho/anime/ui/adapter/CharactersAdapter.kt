package com.seekho.anime.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.seekho.anime.R
import com.seekho.anime.databinding.ItemCharacterBinding
import com.seekho.anime.core.constants.UiConfig
import com.seekho.anime.core.constants.UiConfig.SHOW_IMAGES
import com.seekho.anime.model.AnimeCharacterItem

class CharactersAdapter(
    private val list: List<AnimeCharacterItem>
) : RecyclerView.Adapter<CharactersAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemCharacterBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCharacterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.characterName.text = item.character?.name ?: "N/A"
        val voice = item.voiceActors.firstOrNull()
        val voiceText = if (voice != null) {
            "Voice: ${voice.person?.name ?: "N/A"} (${voice.language ?: ""})"
        } else "—"
        holder.binding.voiceActorName.text = voiceText

        val imageUrl = if (SHOW_IMAGES) {
            voice?.person?.images?.jpg?.imageUrl ?: item.character?.images?.jpg?.imageUrl
        } else null
        holder.binding.characterImage.load(imageUrl) {
            crossfade(true)
            placeholder(R.drawable.logo)
            error(R.drawable.logo)
        }
    }
}
