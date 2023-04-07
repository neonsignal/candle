package com.cosmos.candelabra.ui.watchlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cosmos.candelabra.data.model.Chart
import com.cosmos.candelabra.data.model.ChartPeriod
import com.cosmos.candelabra.data.model.ChartWithQuote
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WatchlistViewModel @Inject constructor(
    stockRepository: StockRepository,
    private val yahooFinanceRepository: YahooFinanceRepository
) : ViewModel() {

    private var fetchJob: Job? = null

    private val _userQuotes: Flow<List<Quote>> = stockRepository
        .getAllQuotes()
        .distinctUntilChangedBy { it.size } // Send updates only when a quote is added or removed

    private val _charts: MutableStateFlow<Resource<List<ChartWithQuote>>> =
        MutableStateFlow(Resource.Loading())
    val charts: StateFlow<Resource<List<ChartWithQuote>>>
        get() = _charts.asStateFlow()

    val userCharts: Flow<List<ChartWithQuote>> = _userQuotes
        .map { quotes ->
            quotes.map { quote ->
                ChartWithQuote(
                    Chart(
                        quote.symbol,
                        quote.currency,
                        quote.price,
                        quote.previousClose,
                        emptyList()
                    ),
                    quote
                )
            }
        }
        .shareIn(viewModelScope, SharingStarted.Lazily, 1)

    private var currentCharts: List<ChartWithQuote>? = null
    private var currentPeriod: ChartPeriod? = null
    private var currentInterval: Long? = null

    fun fetchChartsInRealTime(
        charts: List<ChartWithQuote>? = currentCharts,
        chartPeriod: ChartPeriod = DEFAULT_PERIOD,
        interval: Long = DEFAULT_INTERVAL,
        forceRefresh: Boolean = false
    ) {
        fetchJob?.cancel()

        val immediate = forceRefresh || !(currentCharts == charts &&
                currentPeriod == chartPeriod &&
                currentInterval == interval)

        charts?.let {
            currentCharts = it
            currentPeriod = chartPeriod
            currentInterval = interval

            fetchJob = viewModelScope.launch {
                yahooFinanceRepository.getChartsInRealTime(it, chartPeriod, interval, immediate)
                    .collect { chartList ->
                        _charts.value = chartList
                    }
            }
        } ?: run {
            _charts.value = Resource.Error()
        }
    }

    fun stopFetching() {
        fetchJob?.cancel()
    }

    companion object {
        private const val DEFAULT_INTERVAL: Long = 15 * 1000
        private val DEFAULT_PERIOD = ChartPeriod.DAY_1
    }
}
