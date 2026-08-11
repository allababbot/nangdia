package com.arisman.nangdia.data.repository

import com.arisman.nangdia.data.assembler.TitleDetailAssembler
import com.arisman.nangdia.data.flowResource
import com.arisman.nangdia.domain.model.MediaDetail
import com.arisman.nangdia.domain.model.MediaIdentity
import com.arisman.nangdia.domain.repository.DetailRepository
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DetailRepositoryImpl @Inject constructor(
    private val titleDetailAssembler: TitleDetailAssembler
) : DetailRepository {

    override fun getMediaDetail(identity: MediaIdentity): Flow<Resource<MediaDetail>> = flowResource {
        titleDetailAssembler.load(identity) ?: error("Media details not found")
    }
}
