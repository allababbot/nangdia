package com.arisman.nangdia.domain.repository

import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.domain.model.MediaSearchResult
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.flow.Flow

interface SearchRepository {
    fun searchMedia(
        query: String,
        type: MediaKind? = null,
        year: String? = null
    ): Flow<Resource<List<MediaSearchResult>>>

    fun fetchCast(result: MediaSearchResult): Flow<Resource<List<String>>>

    fun discoverMedia(
        type: MediaKind,
        sortBy: String = "popularity.desc",
        genres: String? = null,
        yearStart: Int? = null,
        yearEnd: Int? = null,
        voteAverageGte: Float? = null,
        language: String? = null
    ): Flow<Resource<List<MediaSearchResult>>>
}
