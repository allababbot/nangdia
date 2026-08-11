package com.arisman.nangdia.domain.use_case

import com.arisman.nangdia.domain.model.MediaDetail
import com.arisman.nangdia.domain.model.MediaIdentity
import com.arisman.nangdia.domain.repository.DetailRepository
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMediaDetailUseCase @Inject constructor(
    private val detailRepository: DetailRepository
) {
    operator fun invoke(
        identity: MediaIdentity
    ): Flow<Resource<MediaDetail>> {
        return detailRepository.getMediaDetail(identity)
    }
}

