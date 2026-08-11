package com.arisman.nangdia.data.repository

import com.arisman.nangdia.data.mapper.*
import com.arisman.nangdia.data.assembler.TitleDetailAssembler
import com.arisman.nangdia.data.remote.MdbListRemoteDataSource
import com.arisman.nangdia.domain.model.MediaDetail
import com.arisman.nangdia.domain.model.MediaIdentity
import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.domain.model.MediaSearchResult
import com.arisman.nangdia.domain.model.PersonDetail
import com.arisman.nangdia.domain.repository.MdbListRepository
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class MdbListRepositoryImpl @Inject constructor(
    private val remoteDataSource: MdbListRemoteDataSource,
    private val titleDetailAssembler: TitleDetailAssembler
) : MdbListRepository {

    override fun searchMedia(
        query: String,
        type: MediaKind?,
        year: String?
    ): Flow<Resource<List<MediaSearchResult>>> = flow {
        emit(Resource.Loading())

        val tmdbResponse = when (type) {
            MediaKind.MOVIE -> remoteDataSource.searchTmdbMovie(query, 1, year)
            MediaKind.SHOW -> remoteDataSource.searchTmdbTv(query, 1, year)
            null -> remoteDataSource.searchTmdb(query, 1) // Multi-search doesn't support year filter efficiently
        }

        if (tmdbResponse is Resource.Success) {
            val results = tmdbResponse.data?.results
                ?.filter {
                    val matchesType = type == null || it.mediaType == type?.wire || (type == MediaKind.SHOW && it.mediaType == "tv")
                    it.mediaType != "person" && matchesType
                }
                ?.map { it.toMediaSearchResult() } ?: emptyList()
            emit(Resource.Success(results))
        } else {
            // Fallback to MDBList if TMDB search fails
            val response = remoteDataSource.searchMdb(query = query, page = 1, type = type?.wire, year = year)
            when (response) {
                is Resource.Success -> {
                    val results = response.data?.search
                        ?.filter {
                            val matchesType = type == null || it.type == type?.wire || (type == MediaKind.SHOW && it.type == "tv")
                            it.type != "person" && matchesType
                        }
                        ?.map { it.toMediaSearchResult() } ?: emptyList()
                    emit(Resource.Success(results))
                }
                is Resource.Error -> {
                    emit(Resource.Error(response.message ?: "Unknown Error"))
                }
                is Resource.Loading -> {}
            }
        }
    }

    override fun getMediaDetail(identity: MediaIdentity): Flow<Resource<MediaDetail>> = flow {
        emit(Resource.Loading())
        val detail = titleDetailAssembler.load(identity)
        if (detail != null) {
            emit(Resource.Success(detail))
        } else {
            emit(Resource.Error("Media details not found"))
        }
    }

    override fun getPopularMovies(): Flow<Resource<List<MediaSearchResult>>> = flow {
        emit(Resource.Loading())
        val response = remoteDataSource.getMdbListItems(
            username = "snoak",
            slug = "todays-most-popular-movies"
        )
        when (response) {
            is Resource.Success -> {
                val results = response.data?.movies?.map { it.toMediaSearchResult() } ?: emptyList()
                emit(Resource.Success(results))
            }
            is Resource.Error -> {
                emit(Resource.Error(response.message ?: "MDBList Popular Movies Error: ${response.message}"))
            }
            is Resource.Loading -> {}
        }
    }

    override fun getPopularTvShows(): Flow<Resource<List<MediaSearchResult>>> = flow {
        emit(Resource.Loading())
        val response = remoteDataSource.getMdbListItems(
            username = "snoak",
            slug = "trakt-s-trending-shows"
        )
        when (response) {
            is Resource.Success -> {
                val results = response.data?.shows?.map { it.toMediaSearchResult() } ?: emptyList()
                emit(Resource.Success(results))
            }
            is Resource.Error -> {
                emit(Resource.Error(response.message ?: "MDBList Popular Shows Error: ${response.message}"))
            }
            is Resource.Loading -> {}
        }
    }

    override fun getDiscoverLists(): Flow<Resource<List<com.arisman.nangdia.domain.model.MdbListMetadata>>> = flow {
        emit(Resource.Loading())
        val response = remoteDataSource.getTopLists(limit = 20)
        when (response) {
            is Resource.Success -> {
                val results = response.data?.map { it.toMdbListMetadata() } ?: emptyList()
                emit(Resource.Success(results))
            }
            is Resource.Error -> {
                emit(Resource.Error(response.message ?: "MDBList Top Lists Error"))
            }
            is Resource.Loading -> {}
        }
    }

    override fun getMdbListMetadata(username: String, slug: String): Flow<Resource<com.arisman.nangdia.domain.model.MdbListMetadata>> = flow {
        emit(Resource.Loading())
        val response = remoteDataSource.getListMetadata(username, slug)
        when (response) {
            is Resource.Success -> {
                if (response.data != null) {
                    emit(Resource.Success(response.data.toMdbListMetadata()))
                } else {
                    emit(Resource.Error("List metadata not found"))
                }
            }
            is Resource.Error -> {
                emit(Resource.Error(response.message ?: "MDBList Metadata Error"))
            }
            is Resource.Loading -> {}
        }
    }

    override fun getMdbList(username: String, slug: String): Flow<Resource<List<MediaSearchResult>>> = flow {
        emit(Resource.Loading())
        val response = remoteDataSource.getMdbListItems(username, slug)
        when (response) {
            is Resource.Success -> {
                val results = (response.data?.movies ?: emptyList()) + (response.data?.shows ?: emptyList())
                emit(Resource.Success(results.map { it.toMediaSearchResult() }))
            }
            is Resource.Error -> {
                emit(Resource.Error(response.message ?: "MDBList List Error: ${response.message}"))
            }
            is Resource.Loading -> {}
        }
    }

    override fun getPersonDetail(personId: Int): Flow<Resource<PersonDetail>> = flow {
        emit(Resource.Loading())
        val detailResponse = remoteDataSource.getPersonDetail(personId)
        val creditsResponse = remoteDataSource.getPersonCombinedCredits(personId)

        if (detailResponse is Resource.Success && detailResponse.data != null) {
            val credits = if (creditsResponse is Resource.Success && creditsResponse.data != null) {
                creditsResponse.data.cast
                    .filter { it.posterPath != null }
                    .sortedByDescending { it.releaseDate ?: it.firstAirDate }
                    .map { it.toPersonCastCredit() }
            } else {
                emptyList()
            }
            emit(Resource.Success(detailResponse.data.toPersonDetail(credits)))
        } else {
            emit(Resource.Error(detailResponse.message ?: "Failed to fetch person details"))
        }
    }

    override fun getTvSeasonDetail(tvId: Int, seasonNumber: Int): Flow<Resource<com.arisman.nangdia.domain.model.MediaSeason>> = flow {
        emit(Resource.Loading())
        val response = remoteDataSource.getTvSeasonDetail(tvId, seasonNumber)
        when (response) {
            is Resource.Success -> {
                val mediaSeason = response.data?.toMediaSeason()
                if (mediaSeason != null) {
                    emit(Resource.Success(mediaSeason))
                } else {
                    emit(Resource.Error("Failed to map season data"))
                }
            }
            is Resource.Error -> {
                emit(Resource.Error(response.message ?: "Failed to fetch season details"))
            }
            is Resource.Loading -> {}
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
    ): Flow<Resource<List<MediaSearchResult>>> = flow {
        emit(Resource.Loading())
        val response = if (type == MediaKind.MOVIE) {
            remoteDataSource.discoverTmdbMovie(
                sortBy = sortBy,
                genres = genres,
                yearStart = yearStart,
                yearEnd = yearEnd,
                voteAverageGte = voteAverageGte,
                language = language
            )
        } else {
            remoteDataSource.discoverTmdbTv(
                sortBy = sortBy,
                genres = genres,
                yearStart = yearStart,
                yearEnd = yearEnd,
                voteAverageGte = voteAverageGte,
                language = language
            )
        }

        when (response) {
            is Resource.Success -> {
                val results = response.data?.results?.map { it.toMediaSearchResult(fallbackMediaType = type) } ?: emptyList()
                emit(Resource.Success(results))
            }
            is Resource.Error -> {
                emit(Resource.Error(response.message ?: "Discovery Error"))
            }
            is Resource.Loading -> {}
        }
    }
}
