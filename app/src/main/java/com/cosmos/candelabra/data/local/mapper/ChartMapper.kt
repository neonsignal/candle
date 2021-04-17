package com.cosmos.candelabra.data.local.mapper

import com.cosmos.candelabra.data.model.Chart
import com.cosmos.candelabra.data.model.db.Quote
import com.cosmos.candelabra.data.remote.api.yahoofinance.model.ChartResult
import com.cosmos.candelabra.data.remote.api.yahoofinance.model.Charts
import com.github.mikephil.charting.data.Entry

object ChartMapper {

    fun dataToEntity(data: ChartResult, quote: Quote): Chart {
        return with(data) {
            Chart(
                meta.symbol,
                quote,
                meta.regularMarketPrice,
                meta.previousClose,
                mapDatesWithPrices(timestamp, indicators.quote.firstOrNull()?.close ?: emptyList())
            )
        }
    }

    fun dataToEntity(data: Charts, quote: Quote): Chart? {
        data.chart.result.firstOrNull()?.let {
            return dataToEntity(it, quote)
        }
        return null
    }

    private fun mapDatesWithPrices(
        timestamps: List<Long>,
        prices: List<Double>
    ): List<Entry> {
        return timestamps.zip(prices) { timestamp, price ->
            Entry(timestamp.toFloat(), price.toFloat())
        }
    }
}
