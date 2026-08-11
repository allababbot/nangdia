package com.arisman.nangdia.domain.repository

import com.arisman.nangdia.domain.model.PersonDetail
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.flow.Flow

interface PersonRepository {
    fun getPersonDetail(personId: Int): Flow<Resource<PersonDetail>>
}
