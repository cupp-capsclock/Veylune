package com.veylune.music.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** Colour helpers: HSL conversions (a picked colour's scheme comes from MaterialKolor, see Theme.kt). */
internal object Hsl {
    fun of(c: Color): FloatArray {
        val r = c.red
        val g = c.green
        val b = c.blue
        val mx = max(r, max(g, b))
        val mn = min(r, min(g, b))
        val l = (mx + mn) / 2f
        if (mx == mn) return floatArrayOf(0f, 0f, l)
        val d = mx - mn
        val s = if (l > 0.5f) d / (2f - mx - mn) else d / (mx + mn)
        val h =
            when (mx) {
                r -> ((g - b) / d + (if (g < b) 6f else 0f))
                g -> ((b - r) / d + 2f)
                else -> ((r - g) / d + 4f)
            } * 60f
        return floatArrayOf(h, s, l)
    }

    fun color(h: Float, s: Float, l: Float, alpha: Float = 1f): Color {
        val c = (1f - abs(2f * l - 1f)) * s
        val hp = ((h % 360f) + 360f) % 360f / 60f
        val x = c * (1f - abs(hp % 2f - 1f))
        val (r, g, b) =
            when (hp.toInt()) {
                0 -> Triple(c, x, 0f)
                1 -> Triple(x, c, 0f)
                2 -> Triple(0f, c, x)
                3 -> Triple(0f, x, c)
                4 -> Triple(x, 0f, c)
                else -> Triple(c, 0f, x)
            }
        val m = l - c / 2f
        return Color((r + m).coerceIn(0f, 1f), (g + m).coerceIn(0f, 1f), (b + m).coerceIn(0f, 1f), alpha)
    }

    /** Keeps hue, limits lightness and saturation (cover tints). */
    fun clamp(c: Color, minL: Float, maxL: Float, maxS: Float): Color {
        val (h, s, l) = of(c)
        return color(h, min(s, maxS), l.coerceIn(minL, maxL))
    }

    fun isGreyish(c: Color): Boolean = of(c)[1] < 0.12f
}

/** Readable text colour on [c]. */
internal fun contentOn(c: Color): Color = if (c.luminanceFast() > 0.55f) Color(0xFF0E1116) else Color.White

internal fun Color.luminanceFast(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

internal fun mix(a: Color, b: Color, t: Float): Color = lerp(a, b, t)

internal fun Color.argb(): Int = toArgb()

/** One tile of the Theme screen: a permanent [id] (stored), the [seed] colour its scheme is generated from. */
class PaletteChoice(val id: String, val seed: Color)

/**
 * The palette tiles of the Theme screen. The [PaletteChoice.id] is what is stored (look_palette_id), so a tile can never
 * be mixed up with another by its colour value or its position; the names live next to the tiles (ThemePage) keyed by id.
 */
val PaletteChoices: List<PaletteChoice> =
    listOf(
        PaletteChoice("crimson", Color(0xFFEC5464)),
        PaletteChoice("rose", Color(0xFFD81B60)),
        PaletteChoice("purple", Color(0xFF8E24AA)),
        PaletteChoice("deep_purple", Color(0xFF5E35B1)),
        PaletteChoice("indigo", Color(0xFF3949AB)),
        PaletteChoice("blue", Color(0xFF1E88E5)),
        PaletteChoice("sky_blue", Color(0xFF039BE5)),
        PaletteChoice("cyan", Color(0xFF00ACC1)),
        PaletteChoice("teal", Color(0xFF00897B)),
        PaletteChoice("green", Color(0xFF43A047)),
        PaletteChoice("light_green", Color(0xFF7CB342)),
        PaletteChoice("lime", Color(0xFFC0CA33)),
        PaletteChoice("yellow", Color(0xFFFDD835)),
        PaletteChoice("amber", Color(0xFFFFB300)),
        PaletteChoice("orange", Color(0xFFFB8C00)),
        PaletteChoice("deep_orange", Color(0xFFF4511E)),
        PaletteChoice("brown", Color(0xFF6D4C41)),
        PaletteChoice("grey", Color(0xFF757575)),
        PaletteChoice("blue_grey", Color(0xFF546E7A)),
    )

/** The seeds of [PaletteChoices], in tile order. */
val PaletteColors: List<Color> = PaletteChoices.map { it.seed }

/** The tile of a stored id, or null. */
fun paletteChoiceById(id: String?): PaletteChoice? = if (id == null) null else PaletteChoices.firstOrNull { it.id == id }

/** The tile whose seed is [argb] (settings stored before the palette id existed, backups), or null. */
fun paletteChoiceBySeed(argb: Int): PaletteChoice? = PaletteChoices.firstOrNull { it.seed.toArgb() == argb }

/** The sea blues of the first Veylune mark, kept as the theme's tertiary colours (the mark itself: ui/components/VeyluneMark). */
object Brand {
    val Navy = Color(0xFF0B2236)
    val Blue = Color(0xFF14507A)
    val Cyan = Color(0xFF6AD1F2)
    val Foam = Color(0xFFEAF8FD)
}
