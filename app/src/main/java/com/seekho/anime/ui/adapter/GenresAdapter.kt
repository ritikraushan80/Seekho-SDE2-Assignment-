package com.seekho.anime.ui.adapter

import android.text.method.LinkMovementMethod
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.RecyclerView
import com.seekho.anime.databinding.GenresItemBinding
import com.seekho.anime.model.Genres


/**
 * Created by Ritik on: 30/01/26
 */

class GenresAdapter(private val list: ArrayList<Genres>) : RecyclerView.Adapter<GenresAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: GenresItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = GenresItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.binding.name.text = item.name ?: "N/A"
        holder.binding.type.text = "Type: ${item.type ?: "N/A"}"

        val url = item.url ?: ""
        val linkText = if (url.isNotEmpty()) "<a href='$url'>$url</a>" else "—"
        holder.binding.url.text = HtmlCompat.fromHtml("Link: $linkText", HtmlCompat.FROM_HTML_MODE_LEGACY)
        holder.binding.url.movementMethod = LinkMovementMethod.getInstance()

    }
}