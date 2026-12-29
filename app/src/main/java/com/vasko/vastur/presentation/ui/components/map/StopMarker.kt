package com.vasko.vastur.presentation.ui.components.map

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withScale
import com.vasko.vastur.R
import com.yandex.mapkit.map.IconStyle
import com.yandex.mapkit.map.PlacemarkMapObject
import com.yandex.runtime.image.ImageProvider
import kotlin.math.ceil

internal fun PlacemarkMapObject.setStopMarker(
    context: Context,
    colors: ColorScheme,
    number: Int,
    name: String,
    labelOnLeft: Boolean
) {
    val density = context.resources.displayMetrics.density
    val text = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = context.resources.getFont(R.font.unbounded_medium)
        textSize = 10f * density
        color = colors.onSurface.toArgb()
    }
    val width = ceil(text.measureText(name).coerceIn(density, 100f * density)).toInt()
    val label = StaticLayout.Builder.obtain(name, 0, name.length, text, width)
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setIncludePad(false)
        .setMaxLines(2)
        .setEllipsize(TextUtils.TruncateAt.END)
        .build()
    val labelWidth = width / density + 12f
    val labelHeight = label.height / density + 8f
    val bitmap = createBitmap(
        ceil((labelWidth + 34f) * density).toInt(),
        ceil(maxOf(40f, labelHeight) * density).toInt()
    )
    val canvas = Canvas(bitmap)
    val x = if (labelOnLeft) labelWidth + 18f else 16f
    val left = if (labelOnLeft) 0f else 34f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.surface.toArgb() }
    canvas.withScale(density, density) {
        drawRoundRect(left, 0f, left + labelWidth, labelHeight, 8f, 8f, paint)
        translate(x, 14f)
        val pin = Path().apply {
            moveTo(0f, 17f)
            cubicTo(-3f, 13f, -12f, 8f, -12f, 0f)
            arcTo(-12f, -12f, 12f, 12f, 180f, 180f, false)
            cubicTo(12f, 8f, 3f, 13f, 0f, 17f)
            close()
        }
        paint.style = Paint.Style.FILL_AND_STROKE
        paint.strokeWidth = 3f
        drawPath(pin, paint)
        paint.style = Paint.Style.FILL
        paint.color = colors.primary.toArgb()
        drawPath(pin, paint)
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = context.resources.getFont(R.font.unbounded_semi_bold)
        paint.textSize = 14f
        paint.color = colors.onPrimary.toArgb()
        drawText(number.toString(), 0f, -(paint.ascent() + paint.descent()) / 2f, paint)
        drawCircle(0f, 22f, 3f, paint.apply { color = colors.surface.toArgb() })
        drawCircle(0f, 22f, 2f, paint.apply { color = colors.secondary.toArgb() })
    }
    canvas.translate((left + 6f) * density, 4f * density)
    label.draw(canvas)
    val anchor = PointF(x * density / bitmap.width, 36f * density / bitmap.height)
    setIcon(ImageProvider.fromBitmap(bitmap), IconStyle().setAnchor(anchor))
}

internal fun PlacemarkMapObject.setRoundMarker(context: Context, colors: ColorScheme, number: Int?) {
    val density = context.resources.displayMetrics.density
    val size = ceil(24 * density).toInt()
    val bitmap = createBitmap(size, size)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    Canvas(bitmap).withScale(density, density) {
        paint.color = colors.surface.toArgb()
        drawCircle(12f, 12f, 10f, paint)
        paint.color = colors.secondary.toArgb()
        if (number == null) {
            drawCircle(12f, 12f, 7f, paint)
        } else {
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 11f
            paint.typeface = context.resources.getFont(R.font.unbounded_medium)
            drawText(number.toString(), 12f, 12f - (paint.ascent() + paint.descent()) / 2f, paint)
        }
    }
    setIcon(ImageProvider.fromBitmap(bitmap))
}
