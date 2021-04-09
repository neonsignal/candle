package com.cosmos.candelabra.data.remote.api.yahoofinance.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Period(
    @Json(name = "timezone")
    val timezone: String,

    @Json(name = "start")
    val start: Int,

    @Json(name = "end")
    val end: Int,

    @Json(name = "gmtoffset")
    val gmtoffset: Int
)
