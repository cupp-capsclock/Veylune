package com.veylune.music.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The palette tiles of the Theme screen (2.4.8): no tile may resolve to another tile's colour, brown stays brown. */
class PaletteChoicesTest {
    @Test
    fun idsAndSeedsAreUnique() {
        assertEquals(PaletteChoices.size, PaletteChoices.map { it.id }.toSet().size)
        assertEquals(PaletteChoices.size, PaletteChoices.map { it.seed.toArgb() }.toSet().size)
    }

    @Test
    fun everyIdResolvesToItself() {
        for (c in PaletteChoices) {
            assertEquals(c.id, paletteChoiceById(c.id)?.id)
            assertEquals(c.id, paletteChoiceBySeed(c.seed.toArgb())?.id)
        }
    }

    @Test
    fun brownIsBrown() {
        val brown = paletteChoiceById("brown")
        assertNotNull(brown)
        val (h, _, _) = Hsl.of(brown!!.seed)
        assertTrue("brown hue $h", h in 5f..35f)
    }

    @Test
    fun brownThemesThePagesNotJustTheAccent() {
        val seed = paletteChoiceById("brown")!!.seed
        for (dark in listOf(true, false)) {
            val p = tintedSurfaces(neutralPalette(dark, false), seed, dark, false)
            for (c in listOf(p.background, p.surface, p.surfaceHigh, p.surfaceHigher, p.sheet)) {
                val (h, s, _) = Hsl.of(c)
                // warm hue (red to orange), never the old navy (hue about 220)
                assertTrue("dark=$dark hue $h", h in 0f..40f || h >= 350f)
                assertTrue("dark=$dark saturation $s", s > 0.1f)
            }
        }
    }

    @Test
    fun pureBlackKeepsABlackPage() {
        val seed = paletteChoiceById("brown")!!.seed
        val p = tintedSurfaces(neutralPalette(true, true), seed, true, true)
        assertEquals(Color.Black, p.background)
    }

    @Test
    fun greySeedsStayGrey() {
        val p = tintedSurfaces(neutralPalette(true, false), paletteChoiceById("grey")!!.seed, true, false)
        assertTrue(Hsl.of(p.background)[1] < 0.08f)
    }
}
