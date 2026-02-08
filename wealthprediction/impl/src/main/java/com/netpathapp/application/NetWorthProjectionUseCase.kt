package com.netpathapp.application

import javax.inject.Inject

/**
 * Usecase for projection net worth given starting data.
 */
class NetWorthProjectionUseCase @Inject constructor() {

    /**
     * Projects a user's net worth given their initial situation.
     * @param startingNetWorth the initial net worth
     * @param annualContribution the annual monetary contribution
     * @param annualReturnRate the annual return on investments
     * @param yearsToGrow the amount of time to grow investments
     *
     * @return [NetWorthPoint] a list of net worth points for each year
     */
    operator fun invoke(
        startingNetWorth: Double,
        annualContribution: Double,
        annualReturnRate: Double, // e.g. 0.07 for 7%
        yearsToGrow: Int,
    ): List<NetWorthPoint> {
        var currentValue = startingNetWorth
        val result = mutableListOf<NetWorthPoint>()

        for (year in 1..yearsToGrow) {
            currentValue = currentValue * (1 + annualReturnRate) + annualContribution
            result.add(NetWorthPoint(year, currentValue))
        }

        return result
    }
}