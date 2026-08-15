package com.arisman.nangdia.data

import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

fun <T> flowResource(block: suspend () -> T): Flow<Resource<T>> = flow {
    emit(Resource.Loading())
    try {
        emit(Resource.Success(block()))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        emit(Resource.Error(e.message ?: "An unexpected error occurred"))
    }
}
