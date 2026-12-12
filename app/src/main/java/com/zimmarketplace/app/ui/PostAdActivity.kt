package com.zimmarketplace.app.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase
import com.zimmarketplace.app.R
import com.zimmarketplace.app.data.AdListing

class PostAdActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_post_ad)

        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etPrice = findViewById<EditText>(R.id.etPrice)
        val etSellerPhone = findViewById<EditText>(R.id.etSellerPhone)
        val etDescription = findViewById<EditText>(R.id.etDescription)
        val btnPublishAd = findViewById<Button>(R.id.btnPublishAd)

        val adsRef = FirebaseDatabase.getInstance().getReference("marketplace_ads")

        btnPublishAd.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val price = etPrice.text.toString().trim()
            val sellerPhone = etSellerPhone.text.toString().trim()
            val description = etDescription.text.toString().trim()

            if (title.isEmpty() || price.isEmpty() || sellerPhone.isEmpty() || description.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val adId = adsRef.push().key ?: return@setOnClickListener
            val listing = AdListing(
                id = adId,
                title = title,
                price = price,
                description = description,
                sellerPhone = sellerPhone,
                createdAt = System.currentTimeMillis()
            )

            adsRef.child(adId).setValue(listing)
                .addOnSuccessListener {
                    Toast.makeText(this, "Ad published!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
