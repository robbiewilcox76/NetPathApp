package com.netpathapp.application

data class NetWorthScreenUiState(
    val title: String,
    val projectedNetWorthList: List<NetWorthPoint>? = null,
)
sealed interface NetWorthScreenIntent

data class ProjectNetWorth(
    val startingNetWorth: Double,
    val annualContribution: Double,
    val annualReturnRate: Double,
    val yearsToGrow: Int,
): NetWorthScreenIntent