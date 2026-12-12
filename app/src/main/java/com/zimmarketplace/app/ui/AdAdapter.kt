package com.zimmarketplace.app.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.zimmarketplace.app.R
import com.zimmarketplace.app.data.AdListing

class AdAdapter(
    private var items: List<AdListing>,
    private val onOrderClick: (AdListing) -> Unit
) : RecyclerView.Adapter<AdAdapter.AdViewHolder>() {

    class AdViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvAdTitle)
        val tvPrice: TextView = view.findViewById(R.id.tvAdPrice)
        val tvDescription: TextView = view.findViewById(R.id.tvAdDescription)
        val tvSellerInfo: TextView = view.findViewById(R.id.tvSellerInfo)
        val btnOrder: Button = view.findViewById(R.id.btnOrderWhatsApp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ad_listing, parent, false)
        return AdViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdViewHolder, position: Int) {
        val ad = items[position]
        holder.tvTitle.text = ad.title
        holder.tvPrice.text = ad.price
        holder.tvDescription.text = ad.description
        holder.tvSellerInfo.text = "WhatsApp: ${ad.sellerPhone}"
        holder.btnOrder.setOnClickListener { onOrderClick(ad) }
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<AdListing>) {
        items = newItems
        notifyDataSetChanged()
    }
}
