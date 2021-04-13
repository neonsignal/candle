package com.cosmos.candelabra.ui.overview

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.cosmos.candelabra.data.local.StockDatabase
import com.cosmos.candelabra.data.local.mapper.QuoteMapper
import com.cosmos.candelabra.data.model.Resource
import com.cosmos.candelabra.data.model.db.Quote
import com.cosmos.candelabra.data.repository.YahooFinanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.CoroutineContext

@HiltViewModel
class OverviewViewModel @Inject constructor(
    private val stockDatabase: StockDatabase,
    private val yahooFinanceRepository: YahooFinanceRepository
) : ViewModel() {

    private val _coroutineContext = viewModelScope.coroutineContext + Dispatchers.IO

    val userQuotes: LiveData<List<Quote>> = stockDatabase
        .quoteDao()
        .getAllQuotes()
        .distinctUntilChangedBy { it.size } // Send updates only when a quote is added or removed
        .asLiveData(_coroutineContext)

    fun fetchQuotesInRealTime(
        quotes: List<Quote>,
        interval: Long = DEFAULT_INTERVAL,
        coroutineContext: CoroutineContext = Dispatchers.IO
    ): Flow<Resource<List<Quote>>> = flow {
        val symbols = quotes.map { it.symbol }

        if (symbols.isEmpty()) {
            emit(Resource.Success<List<Quote>>(emptyList()))
            return@flow
        }

        do {
            var tradeable = false
            val result = yahooFinanceRepository.getQuotesSync(symbols)

            when (result) {
                is Resource.Success -> {
                    val quotesResult = result.data!!.quoteResponse.result
                    val data = QuoteMapper.dataToEntities(quotesResult)

                    viewModelScope.launch(_coroutineContext) {
                        updateQuotes(data)
                    }

                    emit(Resource.Success(data))

                    // Check if at least one quote is tradeable (i.e. market is open)
                    // TODO: Replace with enum value
                    tradeable = quotesResult.find { it.marketState == "REGULAR" } != null
                }
                is Resource.Loading -> emit(Resource.Loading<List<Quote>>())
                is Resource.Error -> {
                    emit(Resource.Error<List<Quote>>(result.message, result.code))
                }
            }

            delay(interval)
        } while (result is Resource.Success && tradeable)
    }.flowOn(coroutineContext)

    fun fetchQuotesInRealTime(
        interval: Long = DEFAULT_INTERVAL,
        coroutinesContext: CoroutineContext = Dispatchers.IO
    ): Flow<Resource<List<Quote>>> {
        userQuotes.value?.let { quotes ->
            return fetchQuotesInRealTime(quotes, interval, coroutinesContext)
        }
        return flow { emit(Resource.Error()) }
    }

    private suspend fun updateQuotes(quotes: List<Quote>) {
        quotes.forEach {
            stockDatabase.quoteDao().update(it)
        }
    }

    companion object {
        private const val DEFAULT_INTERVAL: Long = 10 * 1000
    }
}
