package com.arisman.nangdia.data.repository

import com.arisman.nangdia.data.flowResource
import com.arisman.nangdia.data.mapper.toMediaSearchResult
import com.arisman.nangdia.data.remote.MdbListService
import com.arisman.nangdia.data.remote.dto.MdbListItem
import com.arisman.nangdia.data.remote.dto.MdbListListResponse
import com.arisman.nangdia.domain.model.HomeFeed
import com.arisman.nangdia.domain.model.MediaSearchResult
import com.arisman.nangdia.domain.repository.HomeFeedRepository
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class HomeFeedRepositoryImpl @Inject constructor(
    private val mdbApi: MdbListService
) : HomeFeedRepository {

    override fun getHomeFeed(): Flow<Resource<HomeFeed>> = flowResource {
        coroutineScope {
            val movies = async { fetchList(MOVIES_USER, MOVIES_SLUG) { it.movies } }
            val shows = async { fetchList(SHOWS_USER, SHOWS_SLUG) { it.shows } }
            val movieRow = movies.await()
            val showRow = shows.await()
            if (movieRow == null && showRow == null) {
                error("Home feed unavailable")
            }
            HomeFeed(
                popularMovies = movieRow ?: emptyList(),
                popularTvShows = showRow ?: emptyList()
            )
        }
    }

    private suspend fun fetchList(
        user: String,
        slug: String,
        select: (MdbListListResponse) -> List<MdbListItem>
    ): List<MediaSearchResult>? {
        return try {
            select(mdbApi.getListItems(username = user, slug = slug, limit = LIST_LIMIT))
                .map { it.toMediaSearchResult() }
        } catch (e: Exception) {
            null
        }
    }

    private companion object {
        const val MOVIES_USER = "snoak"
        const val MOVIES_SLUG = "todays-most-popular-movies"
        const val SHOWS_USER = "snoak"
        const val SHOWS_SLUG = "trakt-s-trending-shows"
        const val LIST_LIMIT = 20
    }
}
