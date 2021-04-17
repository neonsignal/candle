package com.cosmos.candelabra.data.local.mapper

import com.cosmos.candelabra.data.model.db.Quote
import com.cosmos.candelabra.data.remote.api.yahoofinance.model.QuoteResult

object QuoteMapper {

    fun dataToEntity(data: QuoteResult): Quote {
        return with(data) {
            Quote(
                symbol,
                shortName,
                currency,
                regularMarketPrice,
                regularMarketPreviousClose,
                regularMarketChange,
                regularMarketChangePercent
            )
        }
    }

    fun dataToEntities(data: List<QuoteResult>): List<Quote> {
        return data.map {
            dataToEntity(it)
        }
    }
}
