package com.arisman.nangdia.domain.repository

import com.arisman.nangdia.domain.model.MdbListMetadata
import com.arisman.nangdia.domain.model.MediaSearchResult
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.flow.Flow

interface ListsRepository {
    fun getPopularMovies(): Flow<Resource<List<MediaSearchResult>>>
    fun getPopularTvShows(): Flow<Resource<List<MediaSearchResult>>>
    fun getDiscoverLists(): Flow<Resource<List<MdbListMetadata>>>
    fun getMdbList(username: String, slug: String): Flow<Resource<List<MediaSearchResult>>>
}
