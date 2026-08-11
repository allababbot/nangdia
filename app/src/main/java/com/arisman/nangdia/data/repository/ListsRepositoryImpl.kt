package com.arisman.nangdia.data.repository

import com.arisman.nangdia.data.flowResource
import com.arisman.nangdia.data.mapper.toMediaSearchResult
import com.arisman.nangdia.data.remote.MdbListService
import com.arisman.nangdia.domain.model.MdbListMetadata
import com.arisman.nangdia.domain.model.MediaSearchResult
import com.arisman.nangdia.domain.repository.ListsRepository
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ListsRepositoryImpl @Inject constructor(
    private val mdbApi: MdbListService
) : ListsRepository {

    override fun getPopularMovies(): Flow<Resource<List<MediaSearchResult>>> = flowResource {
        mdbApi.getListItems(username = "snoak", slug = "todays-most-popular-movies")
            .movies.map { it.toMediaSearchResult() }
    }

    override fun getPopularTvShows(): Flow<Resource<List<MediaSearchResult>>> = flowResource {
        mdbApi.getListItems(username = "snoak", slug = "trakt-s-trending-shows")
            .shows.map { it.toMediaSearchResult() }
    }

    override fun getDiscoverLists(): Flow<Resource<List<MdbListMetadata>>> = flowResource {
        mdbApi.getTopLists(limit = 20).map { it.toMdbListMetadata() }
    }

    override fun getMdbList(username: String, slug: String): Flow<Resource<List<MediaSearchResult>>> = flowResource {
        val response = mdbApi.getListItems(username = username, slug = slug)
        (response.movies + response.shows).map { it.toMediaSearchResult() }
    }
}
