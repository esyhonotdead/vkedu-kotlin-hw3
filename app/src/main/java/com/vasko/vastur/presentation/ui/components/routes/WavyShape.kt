package com.vasko.vastur.presentation.ui.components.routes

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.sin

class WavyShape(private val amplitude: Dp, private val step: Dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val depth = with(density) { amplitude.toPx() }
        val stepPx = with(density) { step.toPx() }
        val columns = (size.width / stepPx).toInt().coerceAtLeast(1)
        val rows = (size.height / stepPx).toInt().coerceAtLeast(1)
        val path = Path()
        path.moveTo(inset(0, depth), inset(0, depth))
        for (i in 1..columns) {
            path.lineTo(size.width * i / columns, inset(i, depth))
        }
        for (i in 1..rows) {
            path.lineTo(size.width - inset(i + 1, depth), size.height * i / rows)
        }
        for (i in columns - 1 downTo 0) {
            path.lineTo(size.width * i / columns, size.height - inset(i + 2, depth))
        }
        for (i in rows - 1 downTo 1) {
            path.lineTo(inset(i + 3, depth), size.height * i / rows)
        }
        path.close()
        return Outline.Generic(path)
    }

    private fun inset(index: Int, depth: Float): Float =
        depth * (1f + sin(index * WAVE_FREQUENCY)) / 2f

    private companion object {
        const val WAVE_FREQUENCY = 2.3f
    }
}
