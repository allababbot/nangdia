package com.arisman.nangdia.domain.model

data class HomeFeed(
    val popularMovies: List<MediaSearchResult> = emptyList(),
    val popularTvShows: List<MediaSearchResult> = emptyList()
)
