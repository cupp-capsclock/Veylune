package com.veylune.music.ui.components

import androidx.compose.ui.graphics.Color

/** The colours of the Veylune mark and its tile: the one place, shared with the launcher drawables. */
internal object VeyluneMarkLook {
    /** The mark on dark grounds (the tile, dark pages) and on light ones (dark ink). */
    val OnDark = Color(0xFFFFFFFF)
    val OnLight = Color(0xFF1A1A1A)

    // the tile
    val TileTop = Color(0xFF000000)
    val TileBottom = Color(0xFF000000)
    val TileRim = listOf(0.0f to Color(0x38FFFFFF), 0.25f to Color(0x0DFFFFFF), 1.0f to Color(0x08FFFFFF))
    const val TILE_RIM_WIDTH = 10.0f
}
