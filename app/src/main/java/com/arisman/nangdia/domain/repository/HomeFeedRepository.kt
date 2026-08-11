package com.arisman.nangdia.domain.repository

import com.arisman.nangdia.domain.model.HomeFeed
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.flow.Flow

interface HomeFeedRepository {
    fun getHomeFeed(): Flow<Resource<HomeFeed>>
}
