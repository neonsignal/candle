package com.cosmos.candelabra.data.model

import com.cosmos.candelabra.data.model.db.Quote
import com.github.mikephil.charting.data.Entry

data class Chart(
    val symbol: String,

    val quote: Quote,

    val price: Double,

    val previousClose: Double,

    val prices: List<Entry>
)
