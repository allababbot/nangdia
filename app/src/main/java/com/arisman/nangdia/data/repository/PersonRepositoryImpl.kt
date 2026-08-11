package com.arisman.nangdia.data.repository

import com.arisman.nangdia.BuildConfig
import com.arisman.nangdia.data.flowResource
import com.arisman.nangdia.data.mapper.toPersonCastCredit
import com.arisman.nangdia.data.mapper.toPersonDetail
import com.arisman.nangdia.data.remote.TmdbService
import com.arisman.nangdia.domain.model.PersonDetail
import com.arisman.nangdia.domain.repository.PersonRepository
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PersonRepositoryImpl @Inject constructor(
    private val tmdbApi: TmdbService
) : PersonRepository {

    override fun getPersonDetail(personId: Int): Flow<Resource<PersonDetail>> = flowResource {
        val detailResponse = tmdbApi.getPerson(personId = personId, apiKey = BuildConfig.TMDB_API_KEY)
        val credits = try {
            tmdbApi.getPersonCredits(personId = personId, apiKey = BuildConfig.TMDB_API_KEY).cast
                .filter { it.posterPath != null }
                .sortedByDescending { it.releaseDate ?: it.firstAirDate }
                .map { it.toPersonCastCredit() }
        } catch (e: Exception) {
            emptyList()
        }
        detailResponse.toPersonDetail(credits)
    }
}
