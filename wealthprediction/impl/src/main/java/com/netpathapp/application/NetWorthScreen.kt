package com.netpathapp.application

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.netpathapp.application.ui.component.NetPathSlider
import com.netpathapp.application.ui.theme.NetPathTheme
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.fixed
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.continuous
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoZoomState
import com.patrykandpatrick.vico.compose.common.fill
import com.patrykandpatrick.vico.core.cartesian.axis.BaseAxis
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.core.common.Defaults
import com.patrykandpatrick.vico.core.common.shader.ShaderProvider
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetWorthScreen(
    initialNetWorth: Double,
) {
    NetPathTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Net Worth") },
                )
            },
        ) { innerPadding ->
            val viewModel: NetWorthScreenViewModel = hiltViewModel()
            NetWorthContent(
                initialNetWorth = initialNetWorth,
                viewModel = viewModel,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

@Composable
fun NetWorthContent(
    initialNetWorth: Double,
    viewModel: NetWorthScreenViewModel,
    modifier: Modifier = Modifier,
) {
    NetPathTheme {
        Column(modifier) {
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Chart(netWorthList: List<NetWorthPoint>, modifier: Modifier = Modifier) {
    Column(modifier) {
        NetPathNetWorthChart(netWorthList)
        val startingNewWorth = remember { mutableFloatStateOf(1f) }
        val annualContribution = remember { mutableFloatStateOf(1f) }
        val rateOfReturn = remember { mutableFloatStateOf(1f) }
        Column(Modifier.padding(horizontal = 10.dp)) {
            NetPathSlider(
                progress = startingNewWorth.floatValue,
                title = "Starting net worth",
                onProgressChange = { startingNewWorth.floatValue = it },
                onScrubFinished = { },
                modifier = Modifier.fillMaxWidth()
            )
            NetPathSlider(
                progress = annualContribution.floatValue,
                title = "Annual contribution",
                onProgressChange = { annualContribution.floatValue = it },
                onScrubFinished = { },
                modifier = Modifier.fillMaxWidth()
            )
            NetPathSlider(
                progress = rateOfReturn.floatValue,
                title = "Rate of return",
                onProgressChange = { rateOfReturn.floatValue = it },
                onScrubFinished = { },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun NetPathNetWorthChart(netWorthList: List<NetWorthPoint>) {
    val modelProducer = remember { CartesianChartModelProducer() }
    val scrollState = rememberVicoScrollState(scrollEnabled = false)
    val zoomState = rememberVicoZoomState(zoomEnabled = false)
    val density = LocalDensity.current
    var chartWidthPx by remember { mutableIntStateOf(0) }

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

    val pointCount = netWorthList.size
    val pointSpacing =
        if (chartWidthPx > 0 && pointCount > 1) {
            with(density) { chartWidthPx.toDp() / (pointCount - 1) }
        } else {
            Defaults.POINT_SPACING.dp
        }

    val lineColor = Color(0xFF2E7D32)
    val areaFill =
        LineCartesianLayer.AreaFill.single(
            fill(
                ShaderProvider.verticalGradient(
                    intArrayOf(
                        lineColor.copy(alpha = 0.9f).toArgb(),
                        lineColor.copy(alpha = 0.8f).toArgb(),
                        lineColor.copy(alpha = 0.7f).toArgb(),
                        lineColor.copy(alpha = 0.6f).toArgb(),
                        lineColor.copy(alpha = 0.5f).toArgb(),
                        lineColor.copy(alpha = 0.4f).toArgb(),
                        lineColor.copy(alpha = 0.3f).toArgb(),
                        lineColor.copy(alpha = 0.2f).toArgb(),
                        lineColor.copy(alpha = 0.01f).toArgb(),
                    )
                )
            )
        )

    val lineLayer = rememberLineCartesianLayer(
        lineProvider = LineCartesianLayer.LineProvider.series(
            LineCartesianLayer.rememberLine(
                fill = LineCartesianLayer.LineFill.single(fill(lineColor)),
                areaFill = areaFill,
                stroke = LineCartesianLayer.LineStroke.continuous(
                    thickness = 1.5.dp,
                    cap = StrokeCap.Round,
                ),
            )
        ),
        pointSpacing = pointSpacing
    )

    CartesianChartHost(
        chart = rememberCartesianChart(
            lineLayer,
            startAxis = VerticalAxis.rememberStart(
                line = null,
                label = null,
                tick = null,
                guideline = null,
                size = BaseAxis.Size.fixed(0.dp),
            ),
            bottomAxis = HorizontalAxis.rememberBottom(
                line = null,
                label = null,
                tick = null,
                guideline = null,
                size = BaseAxis.Size.fixed(0.dp),
            ),
        ),
        modelProducer = modelProducer,
        scrollState = scrollState,
        zoomState = zoomState,
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { chartWidthPx = it.width },
    )
}

@Preview
@Composable
fun PreviewChart() {
    NetPathTheme {
        Surface {
            val previewNetWorthPoints = buildList {
                val rng = Random(42)
                var value = 100_000.0
                val startYear = 1925
                repeat(150) { i ->
                    val drift = 0.06
                    val shock = rng.nextDouble(-0.25, 0.25)
                    value *= (1.0 + drift + shock)
                    value = value.coerceAtLeast(10_000.0)
                    add(NetWorthPoint(year = startYear + i, value = value))
                }
            }
            Chart(previewNetWorthPoints)
        }
    }
}
