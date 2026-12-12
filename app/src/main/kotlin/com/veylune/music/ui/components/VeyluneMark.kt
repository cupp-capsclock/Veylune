package com.veylune.music.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/** The Veylune mark: a V monogram joined by an audio waveform, traced from the brand artwork onto a 512 x 512 grid. */
object VeyluneMark {
    const val CY = 233.5f

    /** The mark's box on the grid. */
    const val LEFT = 9.4f
    const val TOP = 47f
    const val RIGHT = 502.6f
    const val BOTTOM = 420f
    const val BOX_W = RIGHT - LEFT
    const val BOX_H = BOTTOM - TOP

    /** The middle of the box: callers place the mark by this point. */
    const val MID_X = (LEFT + RIGHT) / 2f
    const val MID_Y = (TOP + BOTTOM) / 2f

    /** The mark's colours: [color] for the arc, [bars] for the bars (the loader's accent; the same colour otherwise). */
    class Look(val color: Color, val bars: Color = color)

    /** The mark for a page: white on dark pages, dark ink on light ones. */
    fun forPage(dark: Boolean): Look = Look(if (dark) VeyluneMarkLook.OnDark else VeyluneMarkLook.OnLight)

    /**
     * What the V shows at [reveal] 0..1, in grid units: the whole mark's height, its left edge to [reveal] of its width.
     * All four sides are explicit because DrawScope.clipRect defaults the others to the canvas size in pixels, which
     * inside the grid transform cut the V off on every canvas smaller than about 420 px.
     */
    internal fun revealClip(reveal: Float): Rect =
        Rect(LEFT - CLIP_PAD, TOP - CLIP_PAD, LEFT + (BOX_W + CLIP_PAD) * reveal, BOTTOM + CLIP_PAD)

    private const val CLIP_PAD = 6f

    /**
     * The bars' heights (fractions of the full ones) for a loader at [phase] 0..1: each bar moves between [low] and 1 on
     * a sine, a third of a period after the one on its left, so a soft wave runs left to right.
     */
    fun levels(phase: Float, low: Float, out: FloatArray = FloatArray(3)): FloatArray {
        for (i in 0..2) {
            val t = phase - i / 3f
            val w = 0.5f - 0.5f * cos(2f * Math.PI.toFloat() * t)
            out[i] = low + (1f - low) * w
        }
        return out
    }

    // ---- the app tile (the default launcher icon as one picture) -------------------------------------------------

    /**
     * The corners of the tile: a continuous-curvature rounded square (corner radius 22.37 % of the side, smoothing 0.6),
     * as one list of path steps on a square of side [side]: per corner a cubic, an arc of the corner circle and a cubic.
     * Returned as (kind, values) pairs so the maths can be checked without Android: kind 0 = line to (x, y), 1 = cubic
     * (x1, y1, x2, y2, x, y), 2 = arc (left, top, right, bottom, startDeg, sweepDeg).
     */
    fun squircleSteps(side: Float): List<Pair<Int, FloatArray>> {
        val w = side
        val r = 0.2237f * side
        val s = 0.6f
        val p = (1f + s) * r
        val arcMeasure = Math.toRadians(90.0 * (1.0 - s))
        val arcLen = (sin(arcMeasure / 2.0) * r * sqrt(2.0)).toFloat()
        val alpha = Math.toRadians((90.0 - 90.0 * (1.0 - s)) / 2.0)
        val p3p4 = (r * tan(alpha / 2.0)).toFloat()
        val beta = Math.toRadians(45.0 * s)
        val c = (p3p4 * cos(beta)).toFloat()
        val d = (c * tan(beta)).toFloat()
        val b = (p - arcLen - c - d) / 3f
        val a = 2f * b
        val x0 = w - p
        val half = w / 2f
        // the top-right corner; the others are it turned by 90 degrees about the middle
        fun rot(x: Float, y: Float, k: Int): Pair<Float, Float> {
            var px = x
            var py = y
            repeat(k) {
                val nx = half - (py - half)
                val ny = half + (px - half)
                px = nx
                py = ny
            }
            return px to py
        }
        val out = ArrayList<Pair<Int, FloatArray>>()
        val qx = x0 + a + b + c + arcLen
        val qy = d + arcLen
        for (k in 0..3) {
            val (lx, ly) = rot(w - p, 0f, k)
            out += 0 to floatArrayOf(lx, ly)
            val (c1x, c1y) = rot(x0 + a, 0f, k)
            val (c2x, c2y) = rot(x0 + a + b, 0f, k)
            val (e1x, e1y) = rot(x0 + a + b + c, d, k)
            out += 1 to floatArrayOf(c1x, c1y, c2x, c2y, e1x, e1y)
            // the corner circle: centre (w - r, r) turned with the corner, the arc symmetric about its 45 degree line
            val (ccx, ccy) = rot(w - r, r, k)
            val start = -45f - 45f * (1f - s) + 90f * k
            out += 2 to floatArrayOf(ccx - r, ccy - r, ccx + r, ccy + r, start, 90f * (1f - s))
            val (d1x, d1y) = rot(qx + d, qy + c, k)
            val (d2x, d2y) = rot(qx + d, qy + b + c, k)
            val (e2x, e2y) = rot(qx + d, qy + a + b + c, k)
            out += 1 to floatArrayOf(d1x, d1y, d2x, d2y, e2x, e2y)
        }
        return out
    }

    fun squirclePath(side: Float, left: Float = 0f, top: Float = 0f): Path {
        val path = Path()
        var first = true
        for ((kind, v) in squircleSteps(side)) {
            when (kind) {
                0 -> if (first) {
                    path.moveTo(left + v[0], top + v[1])
                    first = false
                } else {
                    path.lineTo(left + v[0], top + v[1])
                }
                1 -> path.cubicTo(left + v[0], top + v[1], left + v[2], top + v[3], left + v[4], top + v[5])
                else -> path.arcTo(Rect(left + v[0], top + v[1], left + v[2], top + v[3]), v[4], v[5], false)
            }
        }
        path.close()
        return path
    }

    // ---- the shapes ----------------------------------------------------------------------------------------------

    /**
     * Outlines as one cubic Bezier chain each: the start point (x, y), then per segment two control points and the end
     * point (six numbers). The V comes first (the arc reveals it), then the waveform ribbon and its leading tail.
     */
    internal val Outlines: List<FloatArray> =
        listOf(
            floatArrayOf(
                263.92f, 420.51f, 213.38f, 351.55f, 162.83f, 282.58f, 112.28f, 213.62f, 114.95f, 212.26f, 125.15f, 211.96f,
                129.05f, 211.27f, 137.58f, 209.74f, 145.82f, 207.50f, 153.96f, 204.52f, 156.84f, 203.47f, 159.67f, 202.19f,
                162.45f, 200.91f, 163.80f, 200.29f, 165.20f, 199.37f, 166.66f, 199.06f, 167.35f, 198.91f, 167.87f, 199.13f,
                168.53f, 199.26f, 200.22f, 245.03f, 231.92f, 290.79f, 263.62f, 336.56f, 305.32f, 278.90f, 347.02f, 221.25f,
                388.71f, 163.59f, 396.29f, 169.05f, 403.54f, 174.76f, 411.96f, 178.91f, 414.96f, 180.39f, 418.00f, 181.85f,
                421.13f, 183.04f, 424.36f, 184.26f, 427.66f, 185.21f, 430.82f, 186.63f, 404.83f, 223.22f, 378.85f, 259.81f,
                352.86f, 296.41f, 352.78f, 296.43f, 352.69f, 296.46f, 352.61f, 296.48f, 323.05f, 337.82f, 293.49f, 379.17f,
                263.92f, 420.51f,
        ),
            floatArrayOf(
                207.16f, 144.21f, 201.30f, 148.69f, 196.60f, 154.73f, 191.44f, 159.98f, 183.37f, 168.19f, 174.30f, 175.34f,
                164.41f, 181.24f, 124.12f, 205.26f, 69.81f, 201.27f, 29.54f, 179.40f, 22.53f, 175.60f, 15.13f, 171.55f,
                9.18f, 166.20f, 19.77f, 167.83f, 30.17f, 170.57f, 40.78f, 172.15f, 74.52f, 177.19f, 123.77f, 179.38f,
                153.77f, 160.88f, 167.25f, 152.56f, 177.62f, 141.08f, 187.77f, 129.10f, 192.34f, 123.69f, 196.48f, 117.16f,
                202.43f, 113.14f, 206.00f, 110.72f, 210.43f, 109.74f, 214.59f, 111.15f, 219.78f, 112.91f, 223.50f, 117.97f,
                225.98f, 122.63f, 228.72f, 127.78f, 230.34f, 133.62f, 232.00f, 139.18f, 234.76f, 148.43f, 237.09f, 157.77f,
                239.57f, 167.09f, 241.02f, 172.55f, 242.32f, 178.05f, 244.31f, 183.33f, 246.96f, 175.26f, 248.17f, 166.70f,
                249.97f, 158.41f, 254.38f, 138.16f, 258.18f, 117.78f, 262.36f, 97.48f, 264.63f, 86.50f, 266.63f, 75.42f,
                270.69f, 64.92f, 272.84f, 59.37f, 275.60f, 53.50f, 280.47f, 49.81f, 287.94f, 44.14f, 296.26f, 47.28f,
                301.46f, 54.22f, 306.99f, 61.60f, 309.78f, 71.25f, 312.47f, 79.95f, 316.89f, 94.26f, 320.89f, 108.70f,
                325.20f, 123.04f, 327.63f, 131.11f, 329.68f, 139.90f, 333.81f, 147.29f, 336.63f, 143.91f, 338.64f, 139.93f,
                340.66f, 136.03f, 346.20f, 125.32f, 350.97f, 112.59f, 360.42f, 104.63f, 365.79f, 100.11f, 372.90f, 97.66f,
                379.73f, 100.17f, 389.21f, 103.66f, 402.02f, 119.66f, 409.63f, 127.22f, 418.79f, 136.31f, 429.14f, 144.74f,
                440.93f, 150.15f, 456.58f, 157.34f, 473.28f, 159.37f, 490.37f, 158.42f, 494.68f, 158.17f, 498.94f, 157.38f,
                503.25f, 157.18f, 470.26f, 180.84f, 431.22f, 175.21f, 400.85f, 150.47f, 395.66f, 146.24f, 390.78f, 141.58f,
                386.18f, 136.72f, 382.31f, 132.64f, 378.65f, 128.24f, 374.24f, 124.72f, 365.87f, 134.62f, 360.62f, 148.67f,
                354.54f, 160.13f, 352.31f, 164.35f, 350.07f, 168.64f, 346.96f, 172.29f, 343.29f, 176.60f, 338.46f, 180.45f,
                332.50f, 180.37f, 314.62f, 180.14f, 306.53f, 142.85f, 302.31f, 129.24f, 300.17f, 122.31f, 297.96f, 115.40f,
                295.86f, 108.47f, 293.80f, 101.68f, 291.90f, 94.84f, 289.28f, 88.24f, 285.42f, 98.11f, 284.22f, 109.11f,
                282.06f, 119.44f, 277.54f, 141.00f, 273.28f, 162.60f, 268.59f, 184.13f, 266.05f, 195.80f, 263.92f, 208.41f,
                258.02f, 218.95f, 251.38f, 230.80f, 239.61f, 231.88f, 232.12f, 220.10f, 228.05f, 213.69f, 226.01f, 206.18f,
                223.84f, 198.98f, 220.22f, 186.99f, 217.30f, 174.83f, 213.88f, 162.79f, 212.11f, 156.55f, 210.44f, 149.84f,
                207.16f, 144.21f,
        ),
            floatArrayOf(
                87.63f, 160.09f, 78.91f, 149.13f, 71.03f, 137.48f, 62.60f, 126.31f, 57.61f, 119.70f, 52.63f, 113.09f,
                47.79f, 106.38f, 45.33f, 102.98f, 42.67f, 99.71f, 40.64f, 96.02f, 49.48f, 95.48f, 58.43f, 95.87f,
                67.28f, 95.91f, 71.64f, 95.94f, 76.05f, 95.77f, 80.41f, 96.14f, 94.61f, 97.34f, 107.43f, 103.50f,
                117.02f, 114.11f, 120.96f, 118.47f, 124.35f, 123.32f, 127.90f, 128.00f, 133.89f, 135.87f, 140.42f, 143.63f,
                145.54f, 152.10f, 128.90f, 161.42f, 106.19f, 161.66f, 87.63f, 160.09f,
        ),
        )

    internal fun addOutline(path: Path, points: FloatArray, dy: Float = 0f) {
        path.moveTo(points[0], points[1] + dy)
        for (i in 2 until points.size step 6) {
            path.cubicTo(
                points[i], points[i + 1] + dy,
                points[i + 2], points[i + 3] + dy,
                points[i + 4], points[i + 5] + dy,
            )
        }
        path.close()
    }
}

/**
 * Draws the Veylune mark with the middle of its box at [centre], [scale] px per grid unit. [arc] 0..1 reveals the V from
 * left to right; [bars] (the loader's levels) lift the waveform: 1 = at rest; [alpha] fades the whole mark.
 */
fun DrawScope.drawVeyluneMark(
    look: VeyluneMark.Look,
    scale: Float = size.minDimension / 512f,
    centre: Offset = center,
    arc: Float = 1f,
    bars: FloatArray? = null,
    alpha: Float = 1f,
) {
    if (alpha <= 0f) return
    val m = VeyluneMark
    val reveal = arc.coerceIn(0f, 1f)
    val level = bars?.let { it.sum() / it.size } ?: 1f
    withTransform({
        translate(centre.x - m.MID_X * scale, centre.y - m.MID_Y * scale)
        scale(scale, scale, pivot = Offset.Zero)
    }) {
        if (reveal > 0f) {
            val v = Path()
            m.addOutline(v, m.Outlines.first())
            val clip = m.revealClip(reveal)
            clipRect(clip.left, clip.top, clip.right, clip.bottom) { drawPath(v, look.color, alpha = alpha) }
        }
        if (level > 0.01f && m.Outlines.size > 1) {
            val note = Path()
            val lift = (1f - level) * 24f
            for (points in m.Outlines.drop(1)) m.addOutline(note, points, lift)
            drawPath(note, look.bars, alpha = alpha * level.coerceIn(0f, 1f))
        }
    }
}

/**
 * The app tile: the default launcher icon (variant A) as one picture in the smaller square of the scope, centred: a
 * dark squircle (#1C1C1E to #0B0B0C) with a light rim and the white mark. [clip] false fills the whole square (for
 * places that cut their own shape).
 */
fun DrawScope.drawVeyluneTile(clip: Boolean = true) {
    val side = size.minDimension
    val left = (size.width - side) / 2f
    val top = (size.height - side) / 2f
    val k = side / 1024f
    val body: DrawScope.() -> Unit = {
        drawRect(Brush.verticalGradient(0f to VeyluneMarkLook.TileTop, 1f to VeyluneMarkLook.TileBottom, startY = top, endY = top + side), Offset(left, top), Size(side, side))
        // the mark: its box centred on the 1024 tile, 1.62 tile px per grid unit
        drawVeyluneMark(
            VeyluneMark.Look(VeyluneMarkLook.OnDark),
            scale = 1.62f * k,
            centre = Offset(left + 512f * k, top + 512f * k),
        )
    }
    if (!clip) {
        body()
        return
    }
    val shape = VeyluneMark.squirclePath(side, left, top)
    clipPath(shape) { body() }
    // the rim: a light edge, strongest at the top (10 units wide on the 1024 tile, half of it inside)
    drawPath(
        shape,
        Brush.verticalGradient(*VeyluneMarkLook.TileRim.toTypedArray(), startY = top, endY = top + side),
        style = Stroke(VeyluneMarkLook.TILE_RIM_WIDTH * k),
    )
}
