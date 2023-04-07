package com.cosmos.candelabra.ui.overview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cosmos.candelabra.data.model.Resource
import com.cosmos.candelabra.data.model.db.Quote
import com.cosmos.candelabra.data.repository.StockRepository
import com.cosmos.candelabra.data.repository.YahooFinanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OverviewViewModel @Inject constructor(
    stockRepository: StockRepository,
    private val yahooFinanceRepository: YahooFinanceRepository
) : ViewModel() {

    private var fetchJob: Job? = null

    val userQuotes: Flow<List<Quote>> = stockRepository
        .getAllQuotes()
        .distinctUntilChangedBy { it.size } // Send updates only when a quote is added or removed
        .shareIn(viewModelScope, SharingStarted.Lazily, 1)

    private val _quotes: MutableStateFlow<Resource<List<Quote>>> =
        MutableStateFlow(Resource.Loading())
    val quotes: StateFlow<Resource<List<Quote>>>
        get() =  _quotes.asStateFlow()

    private var currentQuotes: List<Quote>? = null
    private var currentInterval: Long? = null

    fun fetchQuotesInRealTime(
        quotes: List<Quote>? = currentQuotes,
        interval: Long = DEFAULT_INTERVAL,
        forceRefresh: Boolean = false
    ) {
        fetchJob?.cancel()

        val immediate = forceRefresh || !(currentQuotes == quotes && currentInterval == interval)

        quotes?.let {
            currentQuotes = it
            currentInterval = interval

            fetchJob = viewModelScope.launch {
                yahooFinanceRepository
                    .getQuotesInRealTime(it, interval, immediate)
                    .collect { quoteList ->
                        _quotes.value = quoteList
                    }
            }
        } ?: run {
            _quotes.value = Resource.Error()
        }
    }

    fun stopFetching() {
        fetchJob?.cancel()
    }

    companion object {
        private const val DEFAULT_INTERVAL: Long = 10 * 1000
    }
}
