package com.veylune.music.ui.components

import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.Color
import com.veylune.music.feature.appearance.ColorMode
import com.veylune.music.feature.appearance.LookPrefs
import com.veylune.music.feature.appearance.ThemeMode
import com.veylune.music.core.settings.Prefs
import com.veylune.music.ui.theme.neutralPalette
import com.veylune.music.ui.theme.paletteChoiceById
import com.veylune.music.ui.theme.tintedSurfaces

/**
 * The colours of the splash for the active theme (2.4.8): white with a dark mark (Putih), elegant brown with a cream
 * and caramel mark (Cokelat, the brown palette tile), black with a white mark (Hitam, dark and pure black). Pure and
 * synchronous, so MainActivity can paint the window with the same colour before the first frame.
 */
object SplashLook {
    /** [background] fills the screen, [ink] is the mark's arc and the word, [bars] the three bars, [lightBars] = dark system-bar icons. */
    class Look(val background: Color, val ink: Color, val bars: Color, val lightBars: Boolean, val name: String)

    val Light = Look(Color(0xFFF5F6F8), Color(0xFF0E1116), Color(0xFF0E1116), lightBars = true, name = "light")
    val Black = Look(Color(0xFF050507), Color(0xFFF4F5F8), Color(0xFFF4F5F8), lightBars = false, name = "dark")
    val PureBlack = Look(Color(0xFF000000), Color(0xFFFFFFFF), Color(0xFFFFFFFF), lightBars = false, name = "black")

    /** The brown page of the app's dark brown theme, so the hand-over to it has no jump; cream mark, caramel bars. */
    val Brown: Look by lazy {
        val seed = paletteChoiceById("brown")!!.seed
        val page = tintedSurfaces(neutralPalette(true, false), seed, dark = true, pureBlack = false).background
        Look(page, Color(0xFFF3E6D8), Color(0xFFD9A66B), lightBars = false, name = "brown")
    }

    /** True when the stored palette is the brown tile (by id, or by its colour on an install from before the id). */
    fun isBrown(colorMode: ColorMode, paletteId: String?, custom: Int): Boolean {
        if (colorMode != ColorMode.CUSTOM) return false
        val seed = LookPrefs.resolveSeed(paletteId, custom)
        return seed == paletteChoiceById("brown")!!.seed.toArgb()
    }

    fun resolve(theme: ThemeMode, colorMode: ColorMode, paletteId: String?, custom: Int, systemDark: Boolean): Look =
        when {
            isBrown(colorMode, paletteId, custom) -> Brown
            theme == ThemeMode.BLACK -> PureBlack
            theme == ThemeMode.DARK -> Black
            theme == ThemeMode.LIGHT -> Light
            systemDark -> Black
            else -> Light
        }

    /** The look for the stored settings (before any composition exists). */
    fun now(prefs: Prefs, systemDark: Boolean): Look =
        resolve(prefs.now(LookPrefs.Theme), prefs.now(LookPrefs.Color), prefs.now(LookPrefs.PaletteId), prefs.now(LookPrefs.CustomColor), systemDark)
}
