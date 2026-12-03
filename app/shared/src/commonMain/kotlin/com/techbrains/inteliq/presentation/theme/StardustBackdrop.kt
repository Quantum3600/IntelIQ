package com.techbrains.inteliq.presentation.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import io.github.quantum3600.stardust.StardustMesh
import io.github.quantum3600.stardust.stardust
import io.github.quantum3600.stardust.utils.rememberSimplexAnimatedMesh
import kotlin.math.abs

@Composable
fun StardustTopGradientBackdrop(
    modifier: Modifier = Modifier,
    seedColor: Color = MaterialTheme.colorScheme.primary
) {
    val w = 4
    val h = 4
    val dynamicMeshPalette = remember(seedColor) {
        generateMeshMatrixFromSeed(seedColor, w, h)
    }
    val anim = rememberSimplexAnimatedMesh(
        w,
        h,
        dynamicMeshPalette,
        animationSpeed = 1.5f,
        noiseIntensity = 0.6f
    )
    val backgroundColor = MaterialTheme.colorScheme.background

    Box(modifier = modifier) {
        StardustMesh(
            modifier = Modifier
                .matchParentSize()
                .stardust(intensity = 0.8f),
            width = w,
            height = h,
            state = anim.state
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.8f to backgroundColor,
                            1.0f to backgroundColor
                        )
                    )
                )
        )
    }
}

fun generateMeshMatrixFromSeed(seedColor: Color, width: Int = 4, height: Int = 4): List<Color> {
    val hsv = FloatArray(3)
    rgbToHsv(seedColor.red, seedColor.green, seedColor.blue, hsv)
    val baseHue = hsv[0]
    val baseSat = hsv[1].coerceAtLeast(0.6f)
    val baseVal = hsv[2].coerceAtLeast(0.75f)

    val list = ArrayList<Color>(width * height)
    for (row in 0 until height) {
        for (col in 0 until width) {
            val colFraction = if (width > 1) col.toFloat() / (width - 1) else 0.5f
            val rowFraction = if (height > 1) row.toFloat() / (height - 1) else 0.5f

            val hueOffset = (colFraction - 0.5f) * 120f + (rowFraction - 0.5f) * 120f
            val hue = (baseHue + hueOffset + 3600f) % 360f

            val sat = (baseSat * (0.80f + 0.20f * colFraction - 0.08f * rowFraction)).coerceIn(0.65f, 1.0f)
            val value = (baseVal * (0.88f + 0.12f * (1f - colFraction * 0.25f))).coerceIn(0.75f, 1.0f)

            list.add(hsvToColor(hue, sat, value))
        }
    }
    return list
}

private fun rgbToHsv(r: Float, g: Float, b: Float, hsv: FloatArray) {
    val max = maxOf(r, maxOf(g, b))
    val min = minOf(r, minOf(g, b))
    val delta = max - min

    hsv[2] = max

    if (max != 0f) {
        hsv[1] = delta / max
    } else {
        hsv[1] = 0f
        hsv[0] = 0f
        return
    }

    if (delta == 0f) {
        hsv[0] = 0f
    } else {
        hsv[0] = when (max) {
            r -> (g - b) / delta + (if (g < b) 6f else 0f)
            g -> (b - r) / delta + 2f
            else -> (r - g) / delta + 4f
        } * 60f
    }
}

private fun hsvToColor(h: Float, s: Float, v: Float): Color {
    val c = v * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = v - c

    val (r1, g1, b1) = when ((h / 60f).toInt() % 6) {
        0 -> Triple(c, x, 0f)
        1 -> Triple(x, c, 0f)
        2 -> Triple(0f, c, x)
        3 -> Triple(0f, x, c)
        4 -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }

    return Color(
        red = (r1 + m).coerceIn(0f, 1f),
        green = (g1 + m).coerceIn(0f, 1f),
        blue = (b1 + m).coerceIn(0f, 1f),
        alpha = 1f
    )
}
