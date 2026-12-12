package com.zimmarketplace.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.zimmarketplace.app.data.AdListing
import com.zimmarketplace.app.ui.AdAdapter
import com.zimmarketplace.app.ui.PostAdActivity

class MainActivity : AppCompatActivity() {

    private val allAds = mutableListOf<AdListing>()
    private lateinit var adapter: AdAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rvAds = findViewById<RecyclerView>(R.id.rvAds)
        val etSearch = findViewById<EditText>(R.id.etSearchAds)
        val fabPostAd = findViewById<FloatingActionButton>(R.id.fabPostAd)

        adapter = AdAdapter(emptyList()) { ad -> handleOrderOnWhatsApp(ad) }
        rvAds.layoutManager = LinearLayoutManager(this)
        rvAds.adapter = adapter

        fabPostAd.setOnClickListener {
            startActivity(Intent(this, PostAdActivity::class.java))
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterAds(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        try {
            val adsRef = FirebaseDatabase.getInstance().getReference("marketplace_ads")
            adsRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    allAds.clear()
                    for (child in snapshot.children) {
                        val item = child.getValue(AdListing::class.java)
                        if (item != null) {
                            allAds.add(item)
                        }
                    }
                    allAds.sortByDescending { it.createdAt }
                    filterAds(etSearch.text?.toString().orEmpty())
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@MainActivity,
                        "Database error: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Firebase init error: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun filterAds(query: String) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            adapter.updateList(allAds.toList())
            return
        }
        val filtered = allAds.filter { ad ->
            ad.title.lowercase().contains(q) ||
                ad.description.lowercase().contains(q) ||
                ad.price.lowercase().contains(q)
        }
        adapter.updateList(filtered)
    }

    private fun handleOrderOnWhatsApp(ad: AdListing) {
        val ordersRef = FirebaseDatabase.getInstance().getReference("marketplace_orders")
        val orderId = ordersRef.push().key
        if (orderId != null) {
            val orderData = mapOf(
                "orderId" to orderId,
                "adId" to ad.id,
                "adTitle" to ad.title,
                "price" to ad.price,
                "sellerPhone" to ad.sellerPhone,
                "createdAt" to System.currentTimeMillis()
            )
            ordersRef.child(orderId).setValue(orderData)
        }

        val cleanPhone = ad.sellerPhone.filter { it.isDigit() }
        val message = Uri.encode("Hello, I would like to order '${ad.title}' (${ad.price}) on ZIM MARKETPLACE.")
        val url = "https://wa.me/$cleanPhone?text=$message"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to open WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }
}
