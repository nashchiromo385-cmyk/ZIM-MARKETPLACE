package com.zimmarketplace.app

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.FirebaseApp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.zimmarketplace.app.ui.PostAdActivity

class MainActivity : AppCompatActivity() {

    private val allAds = mutableListOf<AdListing>()
    private var selectedCategory: String = "All"
    private lateinit var adapter: AdAdapter
    private lateinit var tvEmptyState: TextView
    private lateinit var etSearch: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }

        etSearch = findViewById(R.id.etSearch)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        val rvAds = findViewById<RecyclerView>(R.id.rvAds)
        val fabAddAd = findViewById<FloatingActionButton>(R.id.fabAddAd)

        adapter = AdAdapter(emptyList())
        rvAds.layoutManager = LinearLayoutManager(this)
        rvAds.adapter = adapter

        fabAddAd.setOnClickListener {
            startActivity(Intent(this, PostAdActivity::class.java))
        }

        findViewById<Button>(R.id.btnCatAll).setOnClickListener { selectCategory("All") }
        findViewById<Button>(R.id.btnCatPhones).setOnClickListener { selectCategory("Phones") }
        findViewById<Button>(R.id.btnCatCars).setOnClickListener { selectCategory("Cars") }
        findViewById<Button>(R.id.btnCatProperty).setOnClickListener { selectCategory("Property") }
        findViewById<Button>(R.id.btnCatFashion).setOnClickListener { selectCategory("Fashion") }
        findViewById<Button>(R.id.btnCatElectronics).setOnClickListener { selectCategory("Electronics") }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        loadAdsFromFirebase()
    }

    private fun selectCategory(category: String) {
        selectedCategory = category
        applyFilters()
    }

    private fun loadAdsFromFirebase() {
        val database = FirebaseDatabase.getInstance(
            "https://zimmarketplace-default-rtdb.firebaseio.com"
        )
        val adsRef = database.getReference("marketplace_ads")

        adsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                allAds.clear()
                for (child in snapshot.children) {
                    val ad = child.getValue(AdListing::class.java)
                    if (ad != null) {
                        allAds.add(ad)
                    }
                }
                allAds.sortByDescending { it.createdAt }
                applyFilters()
            }

            override fun onCancelled(error: DatabaseError) {
                applyFilters()
            }
        })
    }

    private fun applyFilters() {
        val query = etSearch.text.toString().trim().lowercase()
        val filtered = allAds.filter { ad ->
            val matchesCategory = selectedCategory.equals("All", ignoreCase = true) ||
                ad.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = query.isEmpty() ||
                ad.title.lowercase().contains(query) ||
                ad.category.lowercase().contains(query) ||
                ad.location.lowercase().contains(query) ||
                ad.description.lowercase().contains(query)
            matchesCategory && matchesQuery
        }

        adapter.updateList(filtered)
        tvEmptyState.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }
}
