package com.arisman.nangdia.domain.model

data class WatchlistMedia(
    // Watchlist identity: provider prefix + media id, see MediaIdentity.watchlistId()
    val id: String,
    val mediaId: String,
    val title: String,
    val poster: String?,
    val mediaType: MediaKind,
    val provider: MediaProvider,
    val year: Int?,
    val score: Int? = null,
    val released: String? = null,
    val releasedDigital: String? = null,
    val addedAt: Long = System.currentTimeMillis()
)

