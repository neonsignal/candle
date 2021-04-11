package com.cosmos.candelabra.data.repository

import com.cosmos.candelabra.data.model.ChartPeriod
import com.cosmos.candelabra.data.model.Resource
import com.cosmos.candelabra.data.remote.api.yahoofinance.YahooFinanceApi
import com.cosmos.candelabra.data.remote.api.yahoofinance.model.Charts
import com.cosmos.candelabra.data.remote.api.yahoofinance.model.Quotes
import com.cosmos.candelabra.data.remote.api.yahoofinance.model.Search
import kotlinx.coroutines.flow.Flow
import java.util.Collections
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class YahooFinanceRepository @Inject constructor(
    private val yahooFinanceApi: YahooFinanceApi
) : BaseRepository() {

    fun getQuote(symbol: String): Flow<Resource<Quotes>> {
        return getQuotes(Collections.singletonList(symbol))
    }

    fun getQuotes(symbols: List<String>): Flow<Resource<Quotes>> {
        val symbolsQuery = symbols.joinToString(",")
        return safeApiCall { yahooFinanceApi.getQuotes(symbolsQuery) }
    }

    suspend fun getQuotesSync(symbols: List<String>): Resource<Quotes> {
        val symbolsQuery = symbols.joinToString(",")
        return safeApiCallSync { yahooFinanceApi.getQuotes(symbolsQuery) }
    }

    fun getChart(symbol: String, chartPeriod: ChartPeriod): Flow<Resource<Charts>> {
        return safeApiCall {
            yahooFinanceApi.getChart(symbol, chartPeriod.range, chartPeriod.interval)
        }
    }

    fun search(query: String): Flow<Resource<Search>> {
        return safeApiCall { yahooFinanceApi.search(query) }
    }
}
