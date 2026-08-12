package com.arisman.nangdia.data.repository

import com.arisman.nangdia.BuildConfig
import com.arisman.nangdia.data.flowResource
import com.arisman.nangdia.data.mapper.toMediaSearchResult
import com.arisman.nangdia.data.remote.MdbListService
import com.arisman.nangdia.data.remote.TmdbService
import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.domain.model.MediaSearchResult
import com.arisman.nangdia.domain.repository.SearchRepository
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchRepositoryImpl @Inject constructor(
    private val mdbApi: MdbListService,
    private val tmdbApi: TmdbService
) : SearchRepository {

    override fun searchMedia(
        query: String,
        type: MediaKind?,
        year: String?
    ): Flow<Resource<List<MediaSearchResult>>> = flowResource {
        val tmdbResponse = try {
            when (type) {
                MediaKind.MOVIE -> tmdbApi.searchMovie(query = query, apiKey = BuildConfig.TMDB_API_KEY, page = 1, year = year)
                MediaKind.SHOW -> tmdbApi.searchTv(query = query, apiKey = BuildConfig.TMDB_API_KEY, page = 1, year = year)
                null -> tmdbApi.searchMulti(query = query, apiKey = BuildConfig.TMDB_API_KEY, page = 1)
            }
        } catch (e: Exception) {
            null
        }

        val tmdbResults = tmdbResponse?.results?.mapNotNull { result ->
            val matchesType = type == null || result.mediaType == type.wire || (type == MediaKind.SHOW && result.mediaType == "tv")
            if (result.mediaType != "person" && matchesType) result.toMediaSearchResult() else null
        }

        if (tmdbResults != null) {
            tmdbResults
        } else {
            // Fallback to MDBList if TMDB search fails
            mdbApi.search(query = query, page = 1).search.mapNotNull { item ->
                val matchesType = type == null || item.type == type.wire || (type == MediaKind.SHOW && item.type == "tv")
                if (item.type != "person" && matchesType) item.toMediaSearchResult() else null
            }
        }
    }

    override fun fetchCast(result: MediaSearchResult): Flow<Resource<List<String>>> = flowResource {
        if (result.cast.isNotEmpty()) {
            result.cast.take(5)
        } else {
            val tmdbId = result.tmdbId
            if (tmdbId != null) {
                val credits = if (result.mediaType == MediaKind.SHOW) {
                    tmdbApi.getTvCredits(tvId = tmdbId, apiKey = BuildConfig.TMDB_API_KEY)
                } else {
                    tmdbApi.getMovieCredits(movieId = tmdbId, apiKey = BuildConfig.TMDB_API_KEY)
                }
                credits.cast.take(5).mapNotNull { it.name }
            } else {
                emptyList()
            }
        }
    }

    override fun discoverMedia(
        type: MediaKind,
        sortBy: String,
        genres: String?,
        yearStart: Int?,
        yearEnd: Int?,
        voteAverageGte: Float?,
        language: String?
    ): Flow<Resource<List<MediaSearchResult>>> = flowResource {
        val response = if (type == MediaKind.MOVIE) {
            tmdbApi.discoverMovie(
                apiKey = BuildConfig.TMDB_API_KEY,
                sortBy = sortBy,
                withGenres = genres,
                releaseDateGte = yearStart?.let { "$it-01-01" },
                releaseDateLte = yearEnd?.let { "$it-12-31" },
                voteAverageGte = voteAverageGte,
                withOriginalLanguage = language
            )
        } else {
            tmdbApi.discoverTv(
                apiKey = BuildConfig.TMDB_API_KEY,
                sortBy = sortBy,
                withGenres = genres,
                firstAirDateGte = yearStart?.let { "$it-01-01" },
                firstAirDateLte = yearEnd?.let { "$it-12-31" },
                voteAverageGte = voteAverageGte,
                withOriginalLanguage = language
            )
        }
        response.results.map { it.toMediaSearchResult(fallbackMediaType = type) }
    }
}
