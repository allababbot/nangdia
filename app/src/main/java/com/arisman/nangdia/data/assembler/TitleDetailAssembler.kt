package com.arisman.nangdia.data.assembler

import com.arisman.nangdia.data.mapper.applyTmdbEnrichment
import com.arisman.nangdia.data.mapper.toBootstrapMediaDetail
import com.arisman.nangdia.data.mapper.toMediaDetail
import com.arisman.nangdia.data.remote.MdbListRemoteDataSource
import com.arisman.nangdia.data.remote.dto.TmdbDetailResponse
import com.arisman.nangdia.domain.model.MediaDetail
import com.arisman.nangdia.domain.model.MediaIdentity
import com.arisman.nangdia.domain.model.MediaProvider
import com.arisman.nangdia.util.Resource
import javax.inject.Inject

class TitleDetailAssembler @Inject constructor(
    private val remoteDataSource: MdbListRemoteDataSource
) {
    suspend fun load(identity: MediaIdentity): MediaDetail? {
        val mdblistResponse = remoteDataSource.getMediaDetails(identity.id, identity.kind.wire, identity.provider.value)

        var base: MediaDetail? = null
        var tmdbData: TmdbDetailResponse? = null

        if (mdblistResponse is Resource.Success && mdblistResponse.data != null) {
            base = mdblistResponse.data.toMediaDetail()
        } else if (identity.provider == MediaProvider.TMDB) {
            val tmdbId = identity.id.toIntOrNull()
            if (tmdbId != null) {
                val tmdbResponse = remoteDataSource.getTmdbDetail(tmdbId, identity.kind.wire)
                if (tmdbResponse is Resource.Success && tmdbResponse.data != null) {
                    tmdbData = tmdbResponse.data
                    base = tmdbData.toBootstrapMediaDetail(identity.kind)
                }
            }
        }

        if (base == null) return null

        if (base.tmdbId != null) {
            val enrichData = tmdbData
                ?: remoteDataSource.getTmdbDetail(base.tmdbId, base.mediaType.wire)
                    .let { if (it is Resource.Success) it.data else null }
            if (enrichData != null) {
                base = applyTmdbEnrichment(base, enrichData)
            }
        }

        return base
    }
}
