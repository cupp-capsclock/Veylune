package com.veylune.music.ui.components

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.veylune.music.feature.appearance.LookPrefs
import com.veylune.music.graph
import com.veylune.music.ui.theme.AppFont
import com.veylune.music.ui.theme.fontFamilyOf
import kotlinx.coroutines.delay

/**
 * The brand splash (FEATURES 2.1), once per app process: the logo builds itself and "Veylune Music" settles under it,
 * about 1.4 s in all, then the page shows. Not replayed when the screen is recreated.
 *
 * Timeline (ms, from the first frame that comes in time): the mark's arc draws in from its top to both ends (0-520),
 * the three bars rise from the bottom with a small level-meter bounce (left 140, middle 210, right 280, 520 each),
 * "VEYLUNE" rises in letter by letter (440-1045, its 7 letters 37.5 ms apart)
 * and the start chime plays with the first step; a still hold while the first page is built underneath (to 1180), then the mark and the words
 * fade out with a slight
 * lift (220 ms). Every step follows the system animator scale; at 0 a still version shows instead.
 *
 * It continues the system's start window: the same window colour and the system's day/night (the Android 12+ start
 * screen shows that colour without an icon, Android 8-11 the window background), so nothing can jump at the hand-over;
 * the frame before the first step is that plain colour. The first frames of a cold start are slow (shaders, glyphs,
 * layers): until frames come in time the finished picture is drawn in the background colour (so nothing shows), so that
 * work is done before the first step instead of eating it. Per frame only alpha, transforms and simple paths change, and
 * the letters are layers that only move and fade.
 */
object Splash {
    @Volatile private var played = false

    /** True once the splash has gone and the page shows (also when it was not played in this process). */
    var gone by mutableStateOf(false)
        private set

    private const val MOTION_END = 1060f
    private const val HOLD_MS = 120L
    private const val EXIT_MS = 300

    /** How long the still version (animator scale 0) shows; the page is built under it meanwhile. */
    private const val STILL_MS = 600L

    /** The warm-up before the first step ends after this many frames in time, or after [WARM_MAX_NS]. */
    private const val WARM_FRAMES = 3
    private const val WARM_FRAME_NS = 25_000_000L
    private const val WARM_MAX_NS = 500_000_000L

    /**
     * The splash time moves on by the frame time but never by more than this per frame: when a frame is late (other
     * start-up work on a slow phone), the picture goes on from where it was instead of skipping a piece.
     */
    private const val MAX_STEP_MS = 34f

    private val Decelerate = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** The bars' rise: decelerating with a small overshoot (about 6 %) before they settle, like a level meter. */
    private val Rise = CubicBezierEasing(0.3f, 1.45f, 0.55f, 1f)
    private val Accelerate = CubicBezierEasing(0.4f, 0f, 1f, 1f)

    /**
     * Shows the splash until it has completely finished and only then shows [content] (owner: the splash must end
     * before the page appears). While the mark animates nothing composes underneath, so the animation stays smooth;
     * data that the first page needs is fetched in the background meanwhile (MainActivity starts it). The page is built
     * during the still hold before the fade, drawn invisibly, and shown at once when the splash has gone, instead of
     * being built only after the fade.
     */
    @Composable
    fun Gate(content: @Composable () -> Unit) {
        val played0 = remember { played }
        var done by remember {
            if (played) gone = true
            mutableStateOf(played)
        }
        var build by remember { mutableStateOf(played) }
        if (build) {
            // the window's own constraints (fixed) pass on to the page, as when it was the root's child
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = if (done) 1f else 0f }, propagateMinConstraints = true) { content() }
        }
        if (done && !played0) {
            LaunchedEffect(Unit) {
                androidx.compose.runtime.withFrameNanos {}
                val ms = android.os.SystemClock.elapsedRealtime() - android.os.Process.getStartElapsedRealtime()
                android.util.Log.i("VeylunePerf", "page shown $ms ms after process start")
            }
        }
        if (!done) {
            Overlay(
                onHold = { build = true },
                onFinished = {
                    done = true
                    gone = true
                },
            )
        }
    }

    @Composable
    fun Overlay(onHold: () -> Unit = {}, onFinished: () -> Unit = {}) {
        var visible by remember { mutableStateOf(!played) }
        if (!visible) return
        val context = LocalContext.current
        val animScale = remember { animatorScale(context) }
        val still = animScale == 0f
        // the finished picture: drawn in the background colour during the warm-up, shown as such in the still version
        val clock = remember { mutableFloatStateOf(MOTION_END) }
        val exit = remember { Animatable(0f) }
        var warm by remember { mutableStateOf(!still) }
        LaunchedEffect(Unit) {
            played = true
            // once per process; silent when the system or the user says so, never takes audio focus
            if (!still) StartupChime.prepare(context)
            if (!still) {
                val first = withFrameNanos { it }
                var last = first
                var inTime = 0
                while (inTime < WARM_FRAMES && last - first < WARM_MAX_NS) {
                    val now = withFrameNanos { it }
                    inTime = if (now - last <= WARM_FRAME_NS) inTime + 1 else 0
                    last = now
                }
                clock.floatValue = 0f
                warm = false
                StartupChime.play()
                last = withFrameNanos { it }
                while (clock.floatValue < MOTION_END) {
                    val now = withFrameNanos { it }
                    val step = ((now - last) / 1_000_000f).coerceAtMost(MAX_STEP_MS) / animScale
                    clock.floatValue = (clock.floatValue + step).coerceAtMost(MOTION_END)
                    last = now
                }
            }
            onHold()
            if (still) {
                delay(STILL_MS)
            } else {
                delay((HOLD_MS * animScale).toLong())
                exit.animateTo(1f, tween(EXIT_MS, easing = Accelerate))
            }
            visible = false
            StartupChime.release()
            onFinished()
        }
        val time = remember(clock) { { clock.floatValue } }
        // the colours of the active theme (2.4.8: white, brown or black), the same ones MainActivity painted the window with
        val prefs = context.graph.prefs
        val systemDark = isSystemInDarkTheme()
        val themeMode by prefs.state(LookPrefs.Theme)
        val colorMode by prefs.state(LookPrefs.Color)
        val paletteId by prefs.state(LookPrefs.PaletteId)
        val custom by prefs.state(LookPrefs.CustomColor)
        // fixed for this splash: a setting changed while it plays must not flash another colour
        val splashLook = remember { SplashLook.resolve(themeMode, colorMode, paletteId, custom, systemDark) }
        val background = splashLook.background
        val ink = splashLook.ink
        val look = remember(splashLook) { VeyluneMark.Look(splashLook.ink, splashLook.bars) }
        // dark status and navigation bar icons on the white splash, light ones on the others
        val view = androidx.compose.ui.platform.LocalView.current
        androidx.compose.runtime.DisposableEffect(splashLook) {
            val window = (view.context as? android.app.Activity)?.window
            val controller = window?.let { androidx.core.view.WindowCompat.getInsetsController(it, view) }
            controller?.isAppearanceLightStatusBars = splashLook.lightBars
            controller?.isAppearanceLightNavigationBars = splashLook.lightBars
            onDispose {}
        }
        // the warm-up draws the same shapes in the background colour
        val hidden = remember(background) { VeyluneMark.Look(background) }
        val markInk = if (warm) background else ink
        val family = remember { fontFamilyOf(AppFont.DEFAULT) }
        val wordStyle = remember(family) { TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = 0.34.em) }
        Box(
            Modifier
                .fillMaxSize()
                .background(background)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
            contentAlignment = Alignment.Center,
        ) {
            // the fade is a layer over the whole screen (the column is centred, so the lift still grows from its middle)
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    val e = exit.value
                    alpha = 1f - e
                    scaleX = 1f + 0.035f * e
                    scaleY = 1f + 0.035f * e
                },
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // the mark's own box (137 x 104 dp)
                    Box(Modifier.size(137.dp, 104.dp).mark(time, if (warm) hidden else look))
                    Spacer(Modifier.height(18.dp))
                    Letters("VEYLUNE", wordStyle, markInk, time, start = 440f, stagger = 37.5f, duration = 380f, rise = 14f, spread = 0f)
                    // empty room under the word, so the mark and the word stay exactly where they were
                    Spacer(Modifier.height(15.5.dp))
                }
            }
        }
    }

    /** 0 to 1: how far [t] is into the step that starts at [start] and lasts [duration]. */
    private fun step(t: Float, start: Float, duration: Float): Float = ((t - start) / duration).coerceIn(0f, 1f)

    /**
     * The mark ([VeyluneMark]) filling the box, at the splash time [time]: the arc draws in from its top to both ends
     * (its flat ends follow), the bars rise one after the other with a small bounce.
     */
    private fun Modifier.mark(time: () -> Float, look: VeyluneMark.Look): Modifier =
        drawBehind {
            val t = time()
            val bars = FloatArray(3) { i -> Rise.transform(step(t, 140f + 70f * i, 520f)) }
            drawVeyluneMark(
                look,
                scale = size.height / VeyluneMark.BOX_H,
                arc = Decelerate.transform(step(t, 0f, 520f)),
                bars = bars,
            )
        }

    /**
     * [text] as one layer per letter, each placed where the whole line's layout puts it (kerning and spacing kept),
     * rising by [rise] dp and fading in, [stagger] ms after the one before; [spread] dp of extra spacing per letter closes
     * in at the same time.
     */
    @Composable
    private fun Letters(text: String, style: TextStyle, color: Color, time: () -> Float, start: Float, stagger: Float, duration: Float, rise: Float, spread: Float) {
        val measurer = rememberTextMeasurer(cacheSize = 0)
        val density = LocalDensity.current
        val line = remember(text, style, density) { measurer.measure(text, style, softWrap = false, maxLines = 1) }
        val xs = remember(line) { FloatArray(text.length) { line.getHorizontalPosition(it, usePrimaryDirection = true) } }
        val risePx = with(density) { rise.dp.toPx() }
        val spreadPx = with(density) { spread.dp.toPx() }
        val centre = (text.length - 1) / 2f
        val box = with(density) { DpSize(line.size.width.toDp(), line.size.height.toDp()) }
        Box(Modifier.size(box)) {
            for (i in text.indices) {
                Text(
                    text[i].toString(),
                    style = style,
                    color = color,
                    softWrap = false,
                    maxLines = 1,
                    modifier =
                        Modifier.graphicsLayer {
                            val p = step(time(), start + i * stagger, duration)
                            val e = Decelerate.transform(p)
                            translationX = xs[i] + (i - centre) * spreadPx * (1f - e)
                            translationY = (1f - e) * risePx
                            alpha = (p / 0.7f).coerceAtMost(1f)
                        },
                )
            }
        }
    }

    /** The system's animator duration scale (developer options, or "Remove animations"); 0 = no animations. */
    private fun animatorScale(context: Context): Float =
        runCatching { Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) }.getOrDefault(1f)
}
