package com.arisman.nangdia.domain.repository

import com.arisman.nangdia.domain.model.MediaDetail
import com.arisman.nangdia.domain.model.MediaIdentity
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.flow.Flow

interface DetailRepository {
    fun getMediaDetail(identity: MediaIdentity): Flow<Resource<MediaDetail>>
}
