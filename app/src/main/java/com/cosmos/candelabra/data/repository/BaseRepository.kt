package com.cosmos.candelabra.data.repository

import com.cosmos.candelabra.data.model.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.CoroutineContext

abstract class BaseRepository {

    fun <T> safeApiCall(
        coroutineContext: CoroutineContext = Dispatchers.Default,
        apiCall: suspend () -> T
    ): Flow<Resource<T>> = flow {
        emit(Resource.Loading<T>())

        runCatching {
            emit(Resource.Success(apiCall.invoke()))
        }.onFailure {
            when (it) {
                is IOException -> emit(Resource.Error<T>(it.message))
                is HttpException -> emit(Resource.Error<T>(it.message(), it.code()))
                else -> emit(Resource.Error<T>())
            }
        }
    }.flowOn(coroutineContext)
}
