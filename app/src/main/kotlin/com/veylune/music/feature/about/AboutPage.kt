package com.veylune.music.feature.about

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.PathFillType
import android.content.Context
import android.content.Intent
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.veylune.music.BuildConfig
import com.veylune.music.R
import com.veylune.music.core.feature.SettingsScope
import com.veylune.music.ui.components.Toasts
import com.veylune.music.ui.components.VeyluneMark
import com.veylune.music.ui.components.drawVeyluneMark
import com.veylune.music.ui.nav.Route
import com.veylune.music.ui.settings.SettingsSection
import com.veylune.music.ui.theme.Au

/**
 * "Tentang" (spec settings.md 6.10): header, update check, developer banner, the TikTok link, and a last row for the
 * open-source licences.
 */
internal object AboutPage {
    private const val TIKTOK_URL = "https://www.tiktok.com/@theonlyonecalledcup?_r=1&_t=ZS-9CAT3q35OzO"
    private val TIKTOK_PACKAGES = listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill")

    @Composable
    fun Content(scope: SettingsScope) {
        val context = LocalContext.current
        val c = Au.colors
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = scope.screen.bottomPadding.calculateBottomPadding())) {
            com.veylune.music.ui.settings.SettingsHeaderFirst()
            // header card: the bare 64 dp mark (white on dark, dark ink on light), "Veylune" at the page-title size, "<version>  ·  universal" (16 dp under
            // the bar, as measured on the old page)
            Row(
                Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp).fillMaxWidth().clip(com.veylune.music.ui.settings.SettingsCardShape).background(c.surface).padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ComposeCanvas(Modifier.size(64.dp)) { drawVeyluneMark(VeyluneMark.forPage(c.dark)) }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("Veylune", style = Au.type.display.copy(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold), color = c.text)
                    Text(
                        stringResource(R.string.look_version_line, BuildConfig.VERSION_NAME) + if (BuildConfig.DEBUG) "  \u00B7  debug" else "",
                        style = com.veylune.music.ui.settings.rowSubStyle(),
                        color = c.muted,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.padding(horizontal = 16.dp)) {
                com.veylune.music.ui.settings.SettingsCard { com.veylune.music.feature.update.UpdateFeature.CheckRow(scope.highlight) }
            }
            Spacer(Modifier.height(24.dp))
            DeveloperBanner()
            Spacer(Modifier.height(4.dp))
            SettingsSection(stringResource(R.string.look_social), top = 0.dp) {
                com.veylune.music.ui.settings.SettingsRow(stringResource(R.string.look_tiktok), icon = BrandIcons.TikTok, value = "@theonlyonecalledcup", onClick = { openTikTok(context) })
            }
            // the open-source licences (docs/LICENCES-AUDIT.md): one quiet row under everything else
            SettingsSection(null) {
                com.veylune.music.ui.settings.SettingsRow(stringResource(R.string.look_licences), onClick = { scope.screen.open(Route.Settings(AboutFeature.LICENCES_PAGE)) })
            }
            Spacer(Modifier.height(48.dp))
        }
    }

    /** Opens the TikTok profile in the TikTok app when installed, otherwise in the browser; never throws. */
    private fun openTikTok(context: Context) {
        val uri = Uri.parse(TIKTOK_URL)
        fun view() = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val opened = TIKTOK_PACKAGES.any { pkg -> runCatching { context.startActivity(view().setPackage(pkg)) }.isSuccess } ||
            runCatching { context.startActivity(view()) }.isSuccess
        if (!opened) Toasts.show(context.getString(R.string.look_open_failed))
    }
}

/** The TikTok mark, drawn as a one-colour glyph (it takes the row's ink colour). */
private object BrandIcons {
    private fun glyph(name: String, d: String): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
            .addPath(addPathNodes(d), pathFillType = PathFillType.EvenOdd, fill = SolidColor(Color.Black))
            .build()

    /** The TikTok note. */
    val TikTok: ImageVector by lazy {
        glyph(
            "tiktok",
            "M16.6 5.6C15.8 4.7 15.4 3.6 15.4 2.5h-3.1v12.6c0 1.45-1.2 2.6-2.6 2.6s-2.6-1.15-2.6-2.6 1.2-2.6 2.6-2.6c0.3 0 0.55 0.05 0.8 0.1V9.4c-0.25-0.05-0.55-0.05-0.8-0.05-3.15 0-5.7 2.55-5.7 5.75S6.55 20.9 9.7 20.9s5.7-2.55 5.7-5.7V8.8c1.25 0.9 2.75 1.4 4.3 1.4V7.1c-1.2 0-2.35-0.55-3.1-1.5Z",
        )
    }
}

/**
 * The developer banner: the bundled video loops muted and fill-cropped (never takes audio focus, pauses with the app),
 * fading into the page colour; the name bottom-left, the avatar with a ring bottom-right.
 */
@Composable
private fun DeveloperBanner() {
    val c = Au.colors
    Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(380.dp).clip(RoundedCornerShape(12.dp)).background(Color.Black)) {
        LoopingVideo(R.raw.dev_banner, Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color.Transparent, 0.38f to Color.Transparent, 0.72f to c.background.copy(alpha = 0.85f), 0.92f to c.background, 1f to c.background)))
        Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            Text("MkdirCup", style = Au.type.display.copy(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold), color = c.text)
        }
        Image(
            painterResource(R.drawable.mkdircup_avatar),
            null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).size(104.dp).clip(CircleShape).border(3.dp, c.background, CircleShape),
        )
    }
}

@Composable
private fun LoopingVideo(raw: Int, modifier: Modifier) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val holder = remember { arrayOfNulls<MediaPlayer>(1) }
    DisposableEffect(lifecycle) {
        val obs = LifecycleEventObserver { _, e ->
            when (e) {
                Lifecycle.Event.ON_PAUSE -> runCatching { holder[0]?.pause() }
                Lifecycle.Event.ON_RESUME -> runCatching { holder[0]?.start() }
                else -> {}
            }
        }
        lifecycle.addObserver(obs)
        onDispose {
            lifecycle.removeObserver(obs)
            runCatching { holder[0]?.release() }
            holder[0] = null
        }
    }
    AndroidView(
        factory = { ctx ->
            TextureView(ctx).apply {
                surfaceTextureListener =
                    object : TextureView.SurfaceTextureListener {
                        override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                            runCatching {
                                val afd = context.resources.openRawResourceFd(raw) ?: return
                                val mp = MediaPlayer()
                                mp.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_UNKNOWN).setContentType(AudioAttributes.CONTENT_TYPE_MOVIE).build())
                                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                                afd.close()
                                mp.setSurface(Surface(st))
                                mp.setVolume(0f, 0f)
                                mp.isLooping = true
                                mp.setOnVideoSizeChangedListener { _, vw, vh -> centerCrop(this@apply, vw, vh) }
                                mp.setOnPreparedListener { it.start() }
                                mp.prepareAsync()
                                holder[0] = mp
                            }
                        }

                        override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) {
                            holder[0]?.let { runCatching { centerCrop(this@apply, it.videoWidth, it.videoHeight) } }
                        }

                        override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                            runCatching { holder[0]?.release() }
                            holder[0] = null
                            return true
                        }

                        override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
                    }
            }
        },
        modifier = modifier,
    )
}

private fun centerCrop(view: TextureView, vw: Int, vh: Int) {
    if (vw <= 0 || vh <= 0 || view.width <= 0 || view.height <= 0) return
    val sx = view.width.toFloat() / vw
    val sy = view.height.toFloat() / vh
    val s = maxOf(sx, sy)
    val m = Matrix()
    m.setScale(vw * s / view.width, vh * s / view.height, view.width / 2f, view.height / 2f)
    view.setTransform(m)
}
