package com.netpathapp.application.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.netpathapp.application.ui.theme.NetPathTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetPathSlider(
    progress: Float,
    modifier: Modifier = Modifier,
    title: String? = null,
    onProgressChange: (Float) -> Unit,
    onScrubFinished: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val trackHeightDp = 6f
    NetPathTheme {
        val interactionSource = remember { MutableInteractionSource() }
        val isDragging by interactionSource.collectIsDraggedAsState()
        val isPressing by interactionSource.collectIsPressedAsState()

        Column(modifier) {
            title?.let {
                Text(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    text = it,
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
            Slider(
                value = progress.coerceIn(0f, 1f),
                onValueChange = { onProgressChange(it.coerceIn(0f, 1f)) },
                onValueChangeFinished = onScrubFinished,
                enabled = enabled,
                modifier = Modifier,
                interactionSource = interactionSource,
                thumb = { _ ->
                    println(isDragging)
                    Box(
                        Modifier
                            .size(16.dp)
                            .graphicsLayer {
                                val s = if (isDragging || isPressing) 1.25f else 1.0f
                                scaleX = s
                                scaleY = s
                            }
                            .clip(CircleShape)
                            .background(colorScheme.primary)
                    )
                },
                track = { state: SliderState ->
                    val lineColor = colorScheme.primary
                    val inactiveColor = colorScheme.outline
                    // We draw a thin rounded track ourselves.
                    Canvas(
                        Modifier
                            .fillMaxWidth()
                            .height(trackHeightDp.dp)
                    ) {
                        val width = size.width
                        val height = size.height
                        val radius = height / 2f

                        // inactive track
                        drawRoundRect(
                            color = inactiveColor,
                            topLeft = Offset(0f, 0f),
                            size = Size(width, height),
                            cornerRadius = CornerRadius(radius, radius)
                        )
                        // active track
                        val activeW = (state.value.coerceIn(0f, 1f) * width)
                        if (activeW > 0f) {
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        lineColor.copy(alpha = 1f),
                                        lineColor.copy(alpha = 0.8f),
                                        lineColor.copy(alpha = 0.6f),
                                        Color.Gray,
                                    ).reversed()
                                ),
                                topLeft = Offset(0f, 0f),
                                size = Size(activeW, height),
                                cornerRadius = CornerRadius(radius, radius)
                            )
                        }
                    }
                }
            )
        }
    }
}

@PreviewLightDark
@Composable
fun PreviewNetPathSlider() {
    NetPathTheme {
        Surface {
            NetPathSlider(
                progress = 0.75f,
                title = "NetPath slider",
                onProgressChange = {},
            )
        }
    }
}
