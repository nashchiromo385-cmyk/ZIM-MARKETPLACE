package com.zimmarketplace.app.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase
import com.zimmarketplace.app.AdListing
import com.zimmarketplace.app.R

class PostAdActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_post_ad)

        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }

        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etPrice = findViewById<EditText>(R.id.etPrice)
        val etCurrency = findViewById<EditText>(R.id.etCurrency)
        val etCategory = findViewById<EditText>(R.id.etCategory)
        val etLocation = findViewById<EditText>(R.id.etLocation)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etDescription = findViewById<EditText>(R.id.etDescription)
        val btnPublishAd = findViewById<Button>(R.id.btnPublishAd)
        val progressPublish = findViewById<ProgressBar>(R.id.progressPublish)

        val database = FirebaseDatabase.getInstance(
            "https://zimmarketplace-default-rtdb.firebaseio.com"
        )
        val adsRef = database.getReference("marketplace_ads")

        btnPublishAd.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val priceText = etPrice.text.toString().trim()
            val currency = etCurrency.text.toString().trim().uppercase()
            val category = etCategory.text.toString().trim()
            val location = etLocation.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val description = etDescription.text.toString().trim()

            if (
                title.isEmpty() ||
                priceText.isEmpty() ||
                currency.isEmpty() ||
                category.isEmpty() ||
                location.isEmpty() ||
                phone.isEmpty() ||
                description.isEmpty()
            ) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val priceValue = priceText.toDoubleOrNull()
            if (priceValue == null || priceValue <= 0.0) {
                etPrice.error = "Enter valid price"
                Toast.makeText(this, "Enter a valid price greater than 0", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val adId = adsRef.push().key
            if (adId == null) {
                Toast.makeText(this, "Failed to generate ad ID", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnPublishAd.isEnabled = false
            progressPublish.visibility = View.VISIBLE

            val listing = AdListing(
                id = adId,
                title = title,
                price = priceValue,
                currency = currency,
                category = category,
                location = location,
                phone = phone,
                description = description,
                createdAt = System.currentTimeMillis()
            )

            adsRef.child(adId).setValue(listing)
                .addOnSuccessListener {
                    btnPublishAd.isEnabled = true
                    progressPublish.visibility = View.GONE
                    Toast.makeText(this, "Ad published!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    btnPublishAd.isEnabled = true
                    progressPublish.visibility = View.GONE
                    Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
