package com.veylune.music.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Queue items play veylune://song/<id>; zaneva://song/<id> and auralys://song/<id> from before the renames are still read. */
class SongUrisTest {
    @Test
    fun newAddressesUseTheVeyluneScheme() {
        assertEquals("veylune://song/dQw4w9WgXcQ", SongUris.song("dQw4w9WgXcQ"))
        assertEquals("veylune://song/local:42", SongUris.song("local:42"))
        assertEquals("veylune://cached/dQw4w9WgXcQ", SongUris.cached("dQw4w9WgXcQ"))
    }

    @Test
    fun everySchemeIsASongScheme() {
        assertTrue(SongUris.isSongScheme("veylune"))
        assertTrue(SongUris.isSongScheme("zaneva"))
        assertTrue(SongUris.isSongScheme("auralys"))
        assertTrue(SongUris.isSongScheme("Veylune"))
        assertTrue(SongUris.isSongScheme("Zaneva"))
        assertFalse(SongUris.isSongScheme("https"))
        assertFalse(SongUris.isSongScheme("file"))
        assertFalse(SongUris.isSongScheme(null))
    }
}
