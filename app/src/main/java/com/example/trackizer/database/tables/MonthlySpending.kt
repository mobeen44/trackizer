package com.example.trackizer.database.tables

data class MonthlySpending(
    val month: String,             // Format: 'YYYY-MM'
    val totalSpendings: Double // or Float, depending on your precision needs
)