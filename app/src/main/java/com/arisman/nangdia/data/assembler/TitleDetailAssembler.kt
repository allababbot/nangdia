package com.arisman.nangdia.data.assembler

import com.arisman.nangdia.data.mapper.applyTmdbEnrichment
import com.arisman.nangdia.data.mapper.toBootstrapMediaDetail
import com.arisman.nangdia.data.mapper.toMediaDetail
import com.arisman.nangdia.data.remote.MdbListRemoteDataSource
import com.arisman.nangdia.data.remote.dto.TmdbDetailResponse
import com.arisman.nangdia.domain.model.MediaDetail
import com.arisman.nangdia.util.Resource
import javax.inject.Inject

class TitleDetailAssembler @Inject constructor(
    private val remoteDataSource: MdbListRemoteDataSource
) {
    suspend fun load(id: String, mediaType: String, provider: String): MediaDetail? {
        val mdblistResponse = remoteDataSource.getMediaDetails(id, mediaType, provider)

        var base: MediaDetail? = null
        var tmdbData: TmdbDetailResponse? = null

        if (mdblistResponse is Resource.Success && mdblistResponse.data != null) {
            base = mdblistResponse.data.toMediaDetail()
        } else if (provider == "tmdb") {
            val tmdbId = id.toIntOrNull()
            if (tmdbId != null) {
                val tmdbResponse = remoteDataSource.getTmdbDetail(tmdbId, mediaType)
                if (tmdbResponse is Resource.Success && tmdbResponse.data != null) {
                    tmdbData = tmdbResponse.data
                    base = tmdbData.toBootstrapMediaDetail(mediaType)
                }
            }
        }

        if (base == null) return null

        if (base.tmdbId != null) {
            val enrichData = tmdbData
                ?: remoteDataSource.getTmdbDetail(base.tmdbId, base.mediaType ?: "movie")
                    .let { if (it is Resource.Success) it.data else null }
            if (enrichData != null) {
                base = applyTmdbEnrichment(base, enrichData)
            }
        }

        return base
    }
}
