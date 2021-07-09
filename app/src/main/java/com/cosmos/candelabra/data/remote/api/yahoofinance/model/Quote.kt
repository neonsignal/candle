package com.cosmos.candelabra.data.remote.api.yahoofinance.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Quote(
    @Json(name = "close")
    val close: List<Double?>,

    @Json(name = "low")
    val low: List<Double?>,

    @Json(name = "volume")
    val volume: List<Long?>,

    @Json(name = "open")
    val `open`: List<Double?>,

    @Json(name = "high")
    val high: List<Double?>
)
