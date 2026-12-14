package com.example.college.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.college.R

data class HomeCard(val iconRes: Int, val title: String, val text: String)

class HomeCarouselAdapter(private val cards: List<HomeCard>) : RecyclerView.Adapter<HomeCarouselAdapter.VH>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(LayoutInflater.from(parent.context).inflate(R.layout.item_home_card, parent, false))
    }
    override fun onBindViewHolder(holder: VH, position: Int) {
        val card = cards[position]
        holder.ivIcon.setImageResource(card.iconRes)
        holder.tvTitle.text = card.title
        holder.tvText.text = card.text
    }
    override fun getItemCount(): Int = cards.size
    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.ivCardIcon)
        val tvTitle: TextView = view.findViewById(R.id.tvCardTitle)
        val tvText: TextView = view.findViewById(R.id.tvCardText)
    }
}