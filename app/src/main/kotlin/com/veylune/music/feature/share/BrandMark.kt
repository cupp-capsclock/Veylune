package com.veylune.music.feature.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.veylune.music.R
import com.veylune.music.ui.components.drawVeyluneTile

/** The Veylune mark used on every poster and share picture. */
object BrandMark {
    /** The app tile (the default launcher icon: dark squircle with a light rim, the white mark), [size] px. */
    fun tile(c: Canvas, left: Float, top: Float, size: Float) {
        c.save()
        c.translate(left, top)
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, androidx.compose.ui.graphics.Canvas(c), Size(size, size)) { drawVeyluneTile() }
        c.restore()
    }

    /** The poster mark's picture: the owner's white mark on a clear background. */
    fun posterIcon(context: Context): Bitmap =
        BitmapFactory.decodeResource(context.resources, R.drawable.veylune_poster_mark, BitmapFactory.Options().apply { inScaled = false })

    /**
     * The mandatory poster mark (FEATURES.md 22.11): bottom centre, on a 58 px line whose bottom is 92 px above the
     * poster's bottom edge. [icon] is the "V" of the name: 52 px tall, standing on the baseline, followed by "eylune" in
     * extra-bold 44, both #F2F4F7 at 97 % with a shadow. Always drawn last.
     */
    fun posterMark(c: Canvas, posterW: Int, posterH: Int, extraBold: Typeface, icon: Bitmap) {
        val line = 58f
        val iconH = 52f
        val iconW = iconH * icon.width / icon.height
        val light = Gfx.withAlpha(0xFFF2F4F7.toInt(), 0.97f)
        val text =
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
                typeface = extraBold
                textSize = 44f
                color = light
                setShadowLayer(10f, 0f, 3f, Gfx.withAlpha(Color.BLACK, 0.55f))
            }
        val word = "eylune"
        // centred by the letters' ink, not their advance width (side bearings would push the lockup off centre)
        val ink = android.graphics.Rect().also { text.getTextBounds(word, 0, word.length, it) }
        // the letters tuck under the wave's right tail, against the V's right arm
        val tuck = iconW * 0.75f + 3f
        val left = (posterW - (tuck + ink.width())) / 2f
        val top = posterH - 92f - line
        val fm = text.fontMetrics
        val baseline = top + line / 2f - (fm.ascent + fm.descent) / 2f
        // only the picture's shape is used, so it takes the text's colour and casts a shadow of its own outline
        val shape = icon.extractAlpha()
        val box = RectF(left, baseline + 1f - iconH, left + iconW, baseline + 1f)
        val smooth = Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG
        val shadow = Paint(smooth).apply { color = Gfx.withAlpha(Color.BLACK, 0.55f); maskFilter = android.graphics.BlurMaskFilter(5f, android.graphics.BlurMaskFilter.Blur.NORMAL) }
        c.drawBitmap(shape, null, RectF(box).apply { offset(0f, 3f) }, shadow)
        c.drawBitmap(shape, null, box, Paint(smooth).apply { color = light })
        c.drawText(word, left + tuck - ink.left, baseline, text)
    }

    /** A footer for share pictures: the logo tile and the name, centred on [cx] with its middle at [cy]. */
    fun footer(c: Canvas, cx: Float, cy: Float, tileSize: Float, textSize: Float, bold: Typeface, color: Int = 0xFFF2F4F7.toInt()) {
        val text = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply { typeface = bold; this.textSize = textSize; this.color = color }
        val gap = tileSize * 0.28f
        val tw = text.measureText("Veylune")
        val left = cx - (tileSize + gap + tw) / 2f
        tile(c, left, cy - tileSize / 2f, tileSize)
        val fm = text.fontMetrics
        c.drawText("Veylune", left + tileSize + gap, cy - (fm.ascent + fm.descent) / 2f, text)
    }
}
