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
