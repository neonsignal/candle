package com.cosmos.candelabra.ui.watchlist

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.size.Scale
import coil.transform.BlurTransformation
import com.cosmos.candelabra.R
import com.cosmos.candelabra.data.model.Chart
import com.cosmos.candelabra.databinding.ItemQuoteWatchlistBinding
import com.cosmos.candelabra.util.CurrencyUtil
import com.cosmos.candelabra.util.extension.formatChangePercent
import com.github.mikephil.charting.components.LimitLine
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.robinhood.ticker.TickerUtils

class WatchlistAdapter : ListAdapter<Chart, WatchlistAdapter.ViewHolder>(CHART_COMPARATOR) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ViewHolder(ItemQuoteWatchlistBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int, payloads: MutableList<Any>) {
        if (payloads.isEmpty()) {
            super.onBindViewHolder(holder, position, payloads)
        } else {
            holder.update(getItem(position))
        }
    }

    fun updateList(charts: List<Chart>) {
        val newList = mutableListOf(*currentList.toTypedArray())

        charts.forEach { newChart ->
            val oldChartIndex = newList.indexOfFirst { it.symbol == newChart.symbol }
            if (oldChartIndex != -1) {
                newList[oldChartIndex] = newChart
            }
        }

        submitList(newList)
    }

    inner class ViewHolder(
        private val binding: ItemQuoteWatchlistBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.price.setCharacterLists(TickerUtils.provideNumberList())
            binding.changePercent.setCharacterLists(TickerUtils.provideNumberList())
        }

        fun bind(chart: Chart) {
            binding.chart = chart

            binding.background.load(R.drawable.quote_card_background) {
                scale(Scale.FILL)
                transformations(BlurTransformation(binding.background.context, 25F, 4F))
            }

            val dataSet = LineDataSet(chart.prices, "Prices").apply {
                mode = LineDataSet.Mode.CUBIC_BEZIER
                cubicIntensity = 0.2F
                isHighlightEnabled = false
                lineWidth = 1F
                color = Color.WHITE
                setDrawCircles(false)
                setDrawValues(false)
            }

            val lineData = LineData(dataSet)

            binding.chartPrices.apply {
                setDrawGridBackground(false)
                setDrawBorders(false)
                setPinchZoom(false)
                setTouchEnabled(false)
                setViewPortOffsets(0F, 10F, 0F, 10F)

                xAxis.isEnabled = false
                axisRight.isEnabled = false
                legend.isEnabled = false
                description.isEnabled = false

                data = lineData
            }

            binding.chartPrices.axisLeft.apply {
                setDrawGridLines(false)
                setDrawAxisLine(false)
                setDrawLabels(false)
                spaceTop = 25F
                spaceBottom = 25F
            }

            updateFigures(chart)
        }

        fun update(chart: Chart) {
            updateFigures(chart)

            val previousClose = chart.previousClose.toFloat()
            val previousCloseLine = LimitLine(previousClose).apply {
                lineWidth = 0.2F
                lineColor = Color.LTGRAY
                enableDashedLine(10F, 10F, 0F)
            }

            binding.chartPrices.axisLeft.apply {
                removeAllLimitLines()
                addLimitLine(previousCloseLine)
            }

            val dataset = binding.chartPrices.data.getDataSetByIndex(0) as? LineDataSet
            dataset?.apply {
                values = chart.prices
                notifyDataSetChanged()
            }

            binding.chartPrices.apply {
                data.notifyDataChanged()
                notifyDataSetChanged()
                invalidate()
                animateX(500)
            }
        }

        private fun updateFigures(chart: Chart) {
            binding.price.text = CurrencyUtil.formatNumber(chart.price, chart.quote.currency)
            binding.previousClose.text = CurrencyUtil.formatNumber(
                chart.previousClose,
                chart.quote.currency
            )
            binding.changePercent.formatChangePercent(chart.quote.changePercent)
        }
    }

    companion object {
        private val CHART_COMPARATOR = object : DiffUtil.ItemCallback<Chart>() {
            override fun areItemsTheSame(oldItem: Chart, newItem: Chart): Boolean {
                return oldItem.symbol == newItem.symbol
            }

            override fun areContentsTheSame(oldItem: Chart, newItem: Chart): Boolean {
                return oldItem.price == newItem.price &&
                        oldItem.prices.size == newItem.prices.size
            }

            override fun getChangePayload(oldItem: Chart, newItem: Chart): Any {
                return newItem
            }
        }
    }
}
