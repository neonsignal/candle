package com.cosmos.candelabra.data.remote.api.yimg

import com.cosmos.candelabra.data.remote.api.yimg.model.Search
import retrofit2.http.GET
import retrofit2.http.Query

interface YimgApi {

    @GET("/autoc.finance.yahoo.com/autoc?region=US&lang=en-US")
    suspend fun search(@Query("query") query: String): Search

    companion object {
        const val BASE_URL = "https://s.yimg.com/"
    }
}
