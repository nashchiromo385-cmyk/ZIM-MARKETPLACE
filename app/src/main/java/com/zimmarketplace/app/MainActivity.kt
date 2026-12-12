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
