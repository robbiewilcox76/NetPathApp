package com.netpathapp.application

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

@HiltViewModel
class NetWorthScreenViewModel @Inject constructor(
    private val netWorthProjectionUseCase: NetWorthProjectionUseCase,
): ViewModel() {

    val uiState = MutableStateFlow(NetWorthScreenUiState("Title"))
    private val _uiState = uiState

    fun handleIntent(intent: NetWorthScreenIntent) {
        when (intent) {
            is ProjectNetWorth -> with(intent) {
                projectNetWorth(startingNetWorth, annualContribution, annualReturnRate, yearsToGrow)
            }
        }
    }

    /**
     * Project net worth
     */
    private fun projectNetWorth(
        startingNetWorth: Double,
        annualContribution: Double,
        annualReturnRate: Double,
        yearsToGrow: Int,
    ) {
        val projectedNetWorth = netWorthProjectionUseCase(
            startingNetWorth,
            annualContribution,
            annualReturnRate,
            yearsToGrow
        )
        println(projectedNetWorth)
        _uiState.value = _uiState.value.copy(
            projectedNetWorthList = projectedNetWorth
        )
    }
}