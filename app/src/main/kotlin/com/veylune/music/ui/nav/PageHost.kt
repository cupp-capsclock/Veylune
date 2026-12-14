package com.veylune.music.ui.nav

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.veylune.music.ui.theme.frameCapped
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** How the pages on screen are moving. */
private enum class PageMove { NONE, PUSH, POP, FADE, TAB }

@Stable
private class PageStage(first: Entry) {
    /** Pages drawn, bottom to top. */
    var layers by mutableStateOf(listOf(first))
    var move by mutableStateOf(PageMove.NONE)

    /** The direction of a tab switch: +1 towards the end of the tab order (Beranda, Cari, Pustaka, Kamu, round to Beranda), -1 back. */
    var dir by mutableStateOf(1)

    /** The slide (spring) and the two fades of the current move, each 0..1. */
    val slide = Animatable(1f)
    val fadeIn = Animatable(1f)
    val fadeOut = Animatable(1f)

    /** The page that was on top last time (to know where a change comes from). */
    var shown: Entry = first
}

/**
 * The pages (spec 8.2). By default every change cross-fades: the new page fades in over 160 ms (FastOutSlowIn) while
 * the old one fades out over 90 ms (FastOutLinearIn). With "Animasi ala iOS" a pushed page slides in from 55 % of the
 * width (spring 0.86 / 400) with a 220 ms fade while the page below moves to -25 % and fades out in 180 ms; going back
 * mirrors it; tab switches (2.4.8) ease in sideways in the direction of the tab order while the old page stays solid. All frame-capped; no dimming, no edge shadow, no in-app edge swipe (the
 * system back gesture triggers the pop). Pages keep their composition while they move; positions are read only in the
 * graphics layer.
 */
@Composable
fun PageHost(nav: Navigator, ios: Boolean, enabled: () -> Boolean, page: @Composable (Entry) -> Unit) {
    val stage = remember { PageStage(nav.current) }
    val iosNow by rememberUpdatedState(ios)

    // follow the navigator
    val current = nav.current
    LaunchedEffect(current.key) {
        val from = stage.shown
        if (from === current) return@LaunchedEffect
        stage.shown = current
        val smooth = com.veylune.music.feature.performance.PerfMode.current.smoothMotion
        val fromTab = nav.tabs.indexOf(from.route)
        val toTab = nav.tabs.indexOf(current.route)
        val tabSwitch = nav.lastWasTabSwitch && fromTab >= 0 && toTab >= 0 && fromTab != toTab
        if (tabSwitch) {
            val last = nav.tabs.lastIndex
            // the round trip Kamu -> Beranda reads as "forward", Beranda -> Kamu as "back"
            stage.dir = if (fromTab == last && toTab == 0) 1 else if (fromTab == 0 && toTab == last) -1 else if (toTab > fromTab) 1 else -1
        }
        val move =
            when {
                tabSwitch && smooth -> PageMove.TAB
                nav.lastWasTabSwitch || !iosNow || !smooth -> PageMove.FADE
                nav.lastWasPush -> PageMove.PUSH
                else -> PageMove.POP
            }
        stage.slide.snapTo(0f)
        stage.fadeIn.snapTo(0f)
        stage.fadeOut.snapTo(0f)
        stage.move = move
        stage.layers = if (move == PageMove.POP) listOf(current, from) else listOf(from, current)
        try {
            coroutineScope {
                when (move) {
                    PageMove.TAB -> {
                        // one gentle slide (about 7 % of the width) with a fade-in of the new page; the old page stays solid under it
                        launch { frameCapped { stage.slide.animateTo(1f, tween(260, easing = FastOutSlowInEasing)) } }
                        launch { frameCapped { stage.fadeIn.animateTo(1f, tween(220, easing = FastOutSlowInEasing)) } }
                    }
                    PageMove.FADE -> {
                        launch { frameCapped { stage.fadeIn.animateTo(1f, tween(160, easing = FastOutSlowInEasing)) } }
                        launch { frameCapped { stage.fadeOut.animateTo(1f, tween(90, easing = FastOutLinearInEasing)) } }
                    }
                    else -> {
                        launch { frameCapped { stage.slide.animateTo(1f, spring(dampingRatio = 0.86f, stiffness = 400f)) } }
                        launch { frameCapped { stage.fadeIn.animateTo(1f, tween(220)) } }
                        launch { frameCapped { stage.fadeOut.animateTo(1f, tween(180)) } }
                    }
                }
            }
        } finally {
            if (stage.shown === current) {
                stage.layers = listOf(current)
                stage.move = PageMove.NONE
            }
        }
    }

    // system back (and its predictive gesture) just pops; the pop transition plays
    PageBack(nav, enabled)

    Box(Modifier.fillMaxSize()) {
        val layers = stage.layers
        layers.forEachIndexed { i, entry ->
            val top = i == layers.lastIndex
            key(entry.key) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val w = size.width
                            val s = stage.slide.value
                            when (stage.move) {
                                PageMove.NONE -> {
                                    translationX = 0f
                                    alpha = 1f
                                }
                                PageMove.FADE -> {
                                    translationX = 0f
                                    alpha = if (top) stage.fadeIn.value else 1f - stage.fadeOut.value
                                }
                                PageMove.TAB -> {
                                    // the new page eases in from the side of the direction; the old one only drifts a little the other way, never fades (no see-through dip)
                                    translationX = if (top) (1f - s) * 0.07f * w * stage.dir else -0.03f * w * s * stage.dir
                                    alpha = if (top) stage.fadeIn.value else 1f
                                }
                                PageMove.PUSH -> {
                                    // the new page on top from 55 %, the old one to -25 %
                                    translationX = if (top) (1f - s) * 0.55f * w else -0.25f * w * s
                                    alpha = if (top) stage.fadeIn.value else 1f - stage.fadeOut.value
                                }
                                PageMove.POP -> {
                                    // the leaving page on top to +55 %, the returning one from -25 %
                                    translationX = if (top) s * 0.55f * w else -0.25f * w * (1f - s)
                                    alpha = if (top) 1f - stage.fadeOut.value else stage.fadeIn.value
                                }
                            }
                        },
                ) { page(entry) }
            }
        }
    }
}

/**
 * Back on a page with a back stack. [enabled] is read here only, so the player sheet passing half its travel (which
 * turns it off) recomposes this alone, not the page host and its pages.
 */
@Composable
private fun PageBack(nav: Navigator, enabled: () -> Boolean) {
    BackHandler(enabled = enabled() && nav.stack.size > 1) { nav.back() }
}
