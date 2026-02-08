package com.netpathapp.application

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.netpathapp.application.ui.theme.NetPathAppTheme
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries

@Composable
fun NetWorthScreen(
    initialNetWorth: Double,
    modifier: Modifier = Modifier,
) {
    NetPathAppTheme {
        val viewModel: NetWorthScreenViewModel = hiltViewModel()
        NetWorthContent(initialNetWorth, viewModel, modifier)
    }
}

@Composable
fun NetWorthContent(
    initialNetWorth: Double,
    viewModel: NetWorthScreenViewModel,
    modifier: Modifier = Modifier,
) {
    NetPathAppTheme {
        val uiState = viewModel.uiState.collectAsState()
        viewModel.handleIntent(
            ProjectNetWorth(
                startingNetWorth = initialNetWorth,
                annualContribution = 30000.0,
                annualReturnRate = 0.07,
                yearsToGrow = 20
            )
        )
        val projectedNetWorth = uiState.value.projectedNetWorthList
        projectedNetWorth?.let {
            Chart(projectedNetWorth)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Chart(netWorthList: List<NetWorthPoint>, modifier: Modifier = Modifier) {
    Column(modifier) {
        VicoLineChart(netWorthList)
        var sliderPosition by remember { mutableFloatStateOf(0.2f) }
        Slider(
            value = sliderPosition,
            onValueChange = { sliderPosition = it },
            thumb = {
                Canvas(
                    modifier = Modifier.size(10.dp)
                ) {
                    drawCircle(
                        color = Color.LightGray,
                        radius = size.minDimension / 2
                    )
                }
            }
        )
    }
}

@Composable
fun VicoLineChart(netWorthList: List<NetWorthPoint>) {
    val modelProducer = remember { CartesianChartModelProducer() }

    Text("Net worth prediction over 20 years with 80k starting balance.")
    LaunchedEffect(Unit) {
        modelProducer.runTransaction {
            lineSeries {
                series(
                    x = netWorthList.map { it.year },
                    y = netWorthList.map {it.value}
                )
            }
        }
    }

    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(),
            startAxis = VerticalAxis.rememberStart(),
            bottomAxis = HorizontalAxis.rememberBottom(),
        ),
        modelProducer = modelProducer,
    )
}
