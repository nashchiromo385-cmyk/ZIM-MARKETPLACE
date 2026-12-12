package com.zimmarketplace.app

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class AdAdapter(
    private var items: List<AdListing>
) : RecyclerView.Adapter<AdAdapter.AdViewHolder>() {

    class AdViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvAdTitle: TextView = itemView.findViewById(R.id.tvAdTitle)
        val tvAdPrice: TextView = itemView.findViewById(R.id.tvAdPrice)
        val tvAdMeta: TextView = itemView.findViewById(R.id.tvAdMeta)
        val tvAdDescription: TextView = itemView.findViewById(R.id.tvAdDescription)
        val btnContactSeller: Button = itemView.findViewById(R.id.btnContactSeller)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ad_listing, parent, false)
        return AdViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdViewHolder, position: Int) {
        val ad = items[position]
        holder.tvAdTitle.text = ad.title
        holder.tvAdPrice.text = String.format(
            Locale.US,
            "%s %.2f",
            ad.currency.ifBlank { "USD" },
            ad.price
        )
        holder.tvAdMeta.text = "${ad.category} • ${ad.location}"
        holder.tvAdDescription.text = ad.description

        holder.btnContactSeller.setOnClickListener {
            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${ad.phone}")
            }
            holder.itemView.context.startActivity(dialIntent)
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<AdListing>) {
        items = newItems
        notifyDataSetChanged()
    }
}
