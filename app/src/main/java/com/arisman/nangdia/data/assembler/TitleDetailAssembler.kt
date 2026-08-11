package com.arisman.nangdia.data.assembler

import com.arisman.nangdia.BuildConfig
import com.arisman.nangdia.data.mapper.applyTmdbEnrichment
import com.arisman.nangdia.data.mapper.toBootstrapMediaDetail
import com.arisman.nangdia.data.mapper.toMediaDetail
import com.arisman.nangdia.data.remote.MdbListService
import com.arisman.nangdia.data.remote.TmdbService
import com.arisman.nangdia.data.remote.dto.TmdbDetailResponse
import com.arisman.nangdia.domain.model.MediaDetail
import com.arisman.nangdia.domain.model.MediaIdentity
import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.domain.model.MediaProvider
import javax.inject.Inject

class TitleDetailAssembler @Inject constructor(
    private val mdbApi: MdbListService,
    private val tmdbApi: TmdbService
) {
    suspend fun load(identity: MediaIdentity): MediaDetail? {
        val mdblistResponse = try {
            mdbApi.getMediaDetails(
                mediaProvider = identity.provider.value,
                mediaType = identity.kind.wire,
                mediaId = identity.id
            )
        } catch (e: Exception) {
            null
        }

        var base: MediaDetail? = mdblistResponse?.toMediaDetail()
        var tmdbData: TmdbDetailResponse? = null

        if (base == null && identity.provider == MediaProvider.TMDB) {
            val tmdbId = identity.id.toIntOrNull()
            if (tmdbId != null) {
                val tmdbResponse = fetchTmdbDetail(tmdbId, identity.kind)
                if (tmdbResponse != null) {
                    tmdbData = tmdbResponse
                    base = tmdbData.toBootstrapMediaDetail(identity.kind)
                }
            }
        }

        if (base == null) return null

        if (base.tmdbId != null) {
            val enrichData = tmdbData ?: fetchTmdbDetail(base.tmdbId, base.mediaType)
            if (enrichData != null) {
                base = applyTmdbEnrichment(base, enrichData)
            }
        }

        return base
    }

    private suspend fun fetchTmdbDetail(tmdbId: Int, kind: MediaKind): TmdbDetailResponse? {
        return try {
            if (kind == MediaKind.SHOW) {
                tmdbApi.getTvDetail(tvId = tmdbId, apiKey = BuildConfig.TMDB_API_KEY)
            } else {
                tmdbApi.getMovieDetail(movieId = tmdbId, apiKey = BuildConfig.TMDB_API_KEY)
            }
        } catch (e: Exception) {
            null
        }
    }
}
