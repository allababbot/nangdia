package com.arisman.nangdia.util

object PopularityFormatUtil {
    fun formatPopularityLabel(popularity: Double?): String? {
        if (popularity == null || popularity <= 0) return null

        return when {
            popularity > 1000 -> "Viral / Blockbuster"
            popularity > 500 -> "Very Popular"
            popularity > 150 -> "Trending"
            popularity > 50 -> "Popular"
            popularity > 20 -> "Fairly Active"
            else -> "Niche / Less Active"
        }
    }
}
