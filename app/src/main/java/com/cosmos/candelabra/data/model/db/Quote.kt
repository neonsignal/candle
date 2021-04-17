package com.cosmos.candelabra.data.model.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quote")
data class Quote(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "symbol")
    val symbol: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "currency")
    val currency: String,

    @ColumnInfo(name = "price")
    val price: Double,

    @ColumnInfo(name = "previousClose")
    val previousClose: Double,

    @ColumnInfo(name = "change")
    val change: Double,

    @ColumnInfo(name = "changePercent")
    val changePercent: Double
)
