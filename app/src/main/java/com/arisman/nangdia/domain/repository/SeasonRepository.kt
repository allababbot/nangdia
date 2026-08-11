package com.arisman.nangdia.domain.repository

import com.arisman.nangdia.domain.model.MediaSeason
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.flow.Flow

interface SeasonRepository {
    fun getTvSeasonDetail(tvId: Int, seasonNumber: Int): Flow<Resource<MediaSeason>>
}
