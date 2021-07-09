package com.cosmos.candelabra.data.repository

import com.cosmos.candelabra.data.model.Resource
import com.cosmos.candelabra.data.remote.api.yimg.YimgApi
import com.cosmos.candelabra.data.remote.api.yimg.model.Search
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class YimgRepository @Inject constructor(private val yimgApi: YimgApi) : BaseRepository() {

    fun search(query: String): Flow<Resource<Search>> {
        return safeApiCall { yimgApi.search(query) }
    }
}
