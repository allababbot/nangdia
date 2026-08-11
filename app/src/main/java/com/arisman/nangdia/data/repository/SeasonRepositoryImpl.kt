package com.arisman.nangdia.data.repository

import com.arisman.nangdia.BuildConfig
import com.arisman.nangdia.data.flowResource
import com.arisman.nangdia.data.mapper.toMediaSeason
import com.arisman.nangdia.data.remote.TmdbService
import com.arisman.nangdia.domain.model.MediaSeason
import com.arisman.nangdia.domain.repository.SeasonRepository
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SeasonRepositoryImpl @Inject constructor(
    private val tmdbApi: TmdbService
) : SeasonRepository {

    override fun getTvSeasonDetail(tvId: Int, seasonNumber: Int): Flow<Resource<MediaSeason>> = flowResource {
        tmdbApi.getTvSeasonDetail(tvId = tvId, seasonNumber = seasonNumber, apiKey = BuildConfig.TMDB_API_KEY)
            .toMediaSeason()
    }
}
