package com.cosmos.candelabra.util.extension

import android.widget.TextView
import androidx.core.content.ContextCompat
import com.cosmos.candelabra.R

fun TextView.formatChange(change: Double) {
    when {
        change > 0 -> {
            text = context.getString(R.string.quote_change_pos, change)
            setTextColor(ContextCompat.getColor(context, R.color.change_positive))
        }
        change < 0 -> {
            text = context.getString(R.string.quote_change_neg, change)
            setTextColor(ContextCompat.getColor(context, R.color.change_negative))
        }
        else -> {
            text = change.toString()
        }
    }
}

fun TextView.formatChangePercent(changePercent: Double) {
    when {
        changePercent > 0 -> {
            text = context.getString(R.string.quote_change_percent_pos, changePercent)
            setTextColor(ContextCompat.getColor(context, R.color.change_positive))
        }
        changePercent < 0 -> {
            text = context.getString(R.string.quote_change_percent_neg, changePercent)
            setTextColor(ContextCompat.getColor(context, R.color.change_negative))
        }
        else -> {
            text = changePercent.toString()
        }
    }
}
