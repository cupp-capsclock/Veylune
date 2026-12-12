package com.veylune.music.feature.appearance

import org.junit.Assert.assertEquals
import org.junit.Test

/** Kaca starts with the iOS icons; Datar keeps Bulat (the owner, 30 Nov 2026). */
class DefaultIconsTest {
    @Test
    fun iconsFollowTheLookWhenNobodyPickedThem() {
        assertEquals(IconStyle.LINE, LookPrefs.defaultIcons(DisplayStyle.GLASS))
        assertEquals(IconStyle.LINE, LookPrefs.defaultIcons(DisplayStyle.FLAT))
    }

    @Test
    fun aFreshInstallIsKacaWithIosIcons() {
        assertEquals(DisplayStyle.GLASS, LookPrefs.Style.default)
        assertEquals(IconStyle.IOS, LookPrefs.Icons.default)
    }
}
