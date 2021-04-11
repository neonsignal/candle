package com.cosmos.candelabra.ui.overview

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OverviewViewModel @Inject constructor(
    private val stockDatabase: StockDatabase,
    private val yahooFinanceRepository: YahooFinanceRepository
) : ViewModel() {

    private val coroutineContext = viewModelScope.coroutineContext + Dispatchers.IO

    private var fetchJob: Job? = null

    val userQuotes: LiveData<List<Quote>> = stockDatabase
        .quoteDao()
        .getAllQuotes()
        .distinctUntilChangedBy { it.size } // Send updates only when a quote is added or removed
        .asLiveData(coroutineContext)

    private val _quotes: MutableLiveData<Resource<List<Quote>>> = MutableLiveData()
    val quotes: LiveData<Resource<List<Quote>>> get() = _quotes

    fun fetchQuotesInRealTime(quotes: List<Quote>, interval: Long = DEFAULT_INTERVAL) {
        fetchJob?.cancel()

        val symbols = quotes.map { it.symbol }

        if (symbols.isEmpty()) {
            _quotes.postValue(Resource.Success(emptyList()))
        }

        fetchJob = viewModelScope.launch(coroutineContext) {
            do {
                var tradeable = false
                val result = yahooFinanceRepository.getQuotesSync(symbols)

                when (result) {
                    is Resource.Success -> {
                        val quotesResult = result.data!!.quoteResponse.result
                        val data = QuoteMapper.dataToEntities(quotesResult)

                        updateQuotes(data)

                        // Check if at least one quote is tradeable (i.e. market is open)
                        // TODO: Replace with enum value
                        tradeable = quotesResult.find { it.marketState == "REGULAR" } != null
                    }
                    is Resource.Loading -> _quotes.postValue(Resource.Loading())
                    is Resource.Error -> {
                        _quotes.postValue(Resource.Error(result.message, result.code))
                    }
                }

                delay(interval)
            } while (isActive && result is Resource.Success && tradeable)
        }
    }

    fun restartFetchingQuotes(interval: Long = DEFAULT_INTERVAL) {
        userQuotes.value?.let { quotes ->
            fetchQuotesInRealTime(quotes, interval)
        }
    }

    fun stopFetchingQuotes() {
        fetchJob?.cancel()
    }

    private suspend fun updateQuotes(quotes: List<Quote>) {
        quotes.forEach {
            stockDatabase.quoteDao().update(it)
        }
        _quotes.postValue(Resource.Success(quotes))
    }

    companion object {
        private const val DEFAULT_INTERVAL: Long = 10 * 1000
    }
}
