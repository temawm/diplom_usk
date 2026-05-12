package com.diplom.food_visor.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun ScannerOverlay(
    modifier: Modifier = Modifier,
    frameWidthFraction: Float = 0.88f,
    frameHeightFraction: Float = 0.26f,
    cornerLength: Dp = 32.dp,
    cornerStroke: Dp = 3.dp,
    frameColor: Color = Color.White,
    dimColor: Color = Color.Black.copy(alpha = 0.52f),
    scanLineColor: Color = Color(0xFF4CAF50)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val scanProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val fw = size.width * frameWidthFraction
        val fh = size.height * frameHeightFraction
        val left = (size.width - fw) / 2f
        val top = (size.height - fh) / 2f
        val right = left + fw
        val bottom = top + fh

        // Затемнённые зоны вокруг рамки
        drawRect(dimColor, topLeft = Offset.Zero, size = Size(size.width, top))
        drawRect(dimColor, topLeft = Offset(0f, top), size = Size(left, fh))
        drawRect(dimColor, topLeft = Offset(right, top), size = Size(size.width - right, fh))
        drawRect(dimColor, topLeft = Offset(0f, bottom), size = Size(size.width, size.height - bottom))

        val cl = cornerLength.toPx()
        val cs = cornerStroke.toPx()

        // Угловые скобки
        // Верхний-левый
        drawLine(frameColor, Offset(left, top + cl), Offset(left, top), cs, StrokeCap.Square)
        drawLine(frameColor, Offset(left, top), Offset(left + cl, top), cs, StrokeCap.Square)
        // Верхний-правый
        drawLine(frameColor, Offset(right - cl, top), Offset(right, top), cs, StrokeCap.Square)
        drawLine(frameColor, Offset(right, top), Offset(right, top + cl), cs, StrokeCap.Square)
        // Нижний-левый
        drawLine(frameColor, Offset(left, bottom - cl), Offset(left, bottom), cs, StrokeCap.Square)
        drawLine(frameColor, Offset(left, bottom), Offset(left + cl, bottom), cs, StrokeCap.Square)
        // Нижний-правый
        drawLine(frameColor, Offset(right - cl, bottom), Offset(right, bottom), cs, StrokeCap.Square)
        drawLine(frameColor, Offset(right, bottom), Offset(right, bottom - cl), cs, StrokeCap.Square)

        // Анимированная линия сканирования
        val scanY = top + fh * scanProgress
        drawLine(
            color = scanLineColor.copy(alpha = 0.85f),
            start = Offset(left + cl / 2, scanY),
            end = Offset(right - cl / 2, scanY),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
