package com.veylune.music.ui.components

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VeyluneMarkTest {
    @Test
    fun outlinesStayInsideTheBox() {
        val m = VeyluneMark
        for (points in m.Outlines) {
            for (i in points.indices step 2) {
                assertTrue(points[i] in (m.LEFT - 6f)..(m.RIGHT + 6f))
                assertTrue(points[i + 1] in (m.TOP - 6f)..(m.BOTTOM + 6f))
            }
        }
    }

    @Test
    fun fullRevealClipsNothing() {
        // the clip must depend on the grid only, never on the canvas size
        val clip = VeyluneMark.revealClip(1f)
        for (points in VeyluneMark.Outlines) {
            for (i in points.indices step 2) {
                assertTrue(points[i] in clip.left..clip.right)
                assertTrue(points[i + 1] in clip.top..clip.bottom)
            }
        }
    }

    /** Android needs the mark again as vector drawables: all of them must be one shape. */
    @Test
    fun drawablesShareOneShape() {
        val drawables = File("src/main/res/drawable")
        val data = Regex("android:pathData=\"([^\"]+)\"")
        fun mark(file: File) = data.findAll(file.readText()).last().groupValues[1]
        val launcher = mark(File(drawables, "ic_launcher_foreground.xml"))
        val others = drawables.listFiles().orEmpty().filter { it.name.startsWith("ic_launcher_fg_") || it.name == "ic_launcher_monochrome.xml" }
        assertTrue(others.isNotEmpty())
        for (file in others) assertEquals(file.name, launcher, mark(file))
    }
}
