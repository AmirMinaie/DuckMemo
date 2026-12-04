package kpt.core.ui.soundItem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kpt.core.designsystem.icon.AppIcons
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DownloadingActionIcon(progress: Float, color: Color) {
    val animatedProgress = animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        label = "downloadProgress",
    )
    Box(
        modifier = Modifier.size(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        WavyCircularProgressIndicator(
            progress = animatedProgress.value,
            color = color,
            trackColor = color.copy(alpha = 0.22f),
            modifier = Modifier.size(32.dp),
        )
        Icon(
            imageVector = AppIcons.Close,
            contentDescription = null,
            tint = color, modifier = Modifier.size(15.dp),
        )
    }
}

@Composable
private fun WavyCircularProgressIndicator(
    progress: Float,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
) {
    val safeProgress = progress.coerceIn(0f, 1f)

    Canvas(
        modifier = modifier,
    ) {
        val strokeWidth = 3.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2f

        val center = Offset(
            x = size.width / 2f,
            y = size.height / 2f,
        )

        drawCircle(
            color = trackColor,
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth),
        )

        if (safeProgress <= 0f) {
            return@Canvas
        }

        val startAngleDegrees = -90f
        val sweepAngleDegrees = 360f * safeProgress

        val waveCount = 5.5f
        val waveAmplitude = 1.5f

        val stepCount = maxOf(
            2,
            (safeProgress * 180f).toInt(),
        )

        val path = Path()

        for (index in 0..stepCount) {
            val fraction = index.toFloat() / stepCount.toFloat()

            val angleDegrees = startAngleDegrees + sweepAngleDegrees * fraction

            val angleRadians = angleDegrees * (PI.toFloat() / 180f)

            val waveOffset = sin(
                fraction * waveCount * 2f * PI.toFloat(),
            ) * waveAmplitude

            val currentRadius = radius + waveOffset

            val x = center.x + cos(angleRadians) * currentRadius

            val y = center.y + sin(angleRadians) * currentRadius

            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
            ),
        )
    }
}
