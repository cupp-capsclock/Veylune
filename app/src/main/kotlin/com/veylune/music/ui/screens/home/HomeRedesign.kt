package com.veylune.music.ui.screens.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veylune.engine.model.Track
import com.veylune.engine.model.pick
import com.veylune.engine.model.sized
import com.veylune.music.R
import com.veylune.music.core.feature.ScreenScope
import com.veylune.music.feature.you.*
import com.veylune.music.ui.components.ItemActions
import com.veylune.music.ui.components.SpecCover
import com.veylune.music.ui.components.Ts
import com.veylune.music.ui.components.placeholderColor
import com.veylune.music.ui.nav.Route
import com.veylune.music.ui.screens.common.YtScreens
import com.veylune.music.ui.theme.Au
import java.time.DayOfWeek
import java.time.format.TextStyle

/** The song in the player, under the greeting. Fixed height, so the page never shifts when a song starts. */
@Composable
internal fun NowPlayingCard(screen: ScreenScope) {
    val meta = screen.player.current?.mediaMetadata
    val c = Au.colors
    Row(
        Modifier.fillMaxWidth().padding(horizontal = HomeLayout.INSET.dp).height(64.dp)
            .catalogTap(0.97f) { if (meta != null) screen.player.toggle() }
            .clip(RoundedCornerShape(16.dp)).background(c.surface).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpecCover(meta?.artworkUri?.toString(), Modifier.size(48.dp).background(c.surfaceHigh, RoundedCornerShape(10.dp)), radius = 10.dp)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            if (meta == null) {
                Text(stringResource(R.string.home_nothing_playing), style = Ts.button, color = c.muted, maxLines = 1)
            } else {
                Text(stringResource(R.string.home_now_playing), style = Ts.caption, color = c.muted, maxLines = 1)
                Text(listOfNotNull(meta.title, meta.artist).joinToString(" • "), style = Ts.button, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

private val CARD = RoundedCornerShape(28.dp)

/** "Pilihan untuk Kamu": large covers, one centred with its neighbours peeking, snapping page by page. */
@Composable
internal fun FeaturedCarousel(s: Sec, m: HomeMetrics, screen: ScreenScope, actions: ItemActions, onPeek: (Track, Rect) -> Unit) {
    val tracks = s.tracks
    val side = (m.width * 0.74f).coerceAtMost(360f)
    val pager = rememberPagerState { tracks.size }
    val px = HomeLayout.coverPx(side, LocalDensity.current.density)
    Column {
        CatalogHeader(stringResource(R.string.home_quick_picks), onPlayAll = { screen.player.playList(tracks, 0) })
        HorizontalPager(
            state = pager,
            pageSize = PageSize.Fixed(side.dp),
            // the first cover lines up with the section title; the end padding lets the last page snap to the same line
            contentPadding = PaddingValues(start = HomeLayout.INSET.dp, end = (m.width - side - HomeLayout.INSET).coerceAtLeast(HomeLayout.INSET).dp),
            pageSpacing = 8.dp,
            beyondViewportPageCount = 1,
            key = { tracks[it].videoId + ":" + it },
        ) { i ->
            val t = tracks[i]
            val placed = remember { arrayOfNulls<LayoutCoordinates>(1) }
            Box(
                Modifier.size(side.dp)
                    .onGloballyPositioned { placed[0] = it }
                    .catalogTap(0.96f, onLongClick = { placed[0]?.takeIf { it.isAttached }?.let { onPeek(t, it.boundsInWindow()) } }) { actions.onPlay(t, tracks) }
                    .clip(CARD).background(Au.colors.surfaceHigh),
            ) {
                SpecCover(t.thumbnails.pick(px)?.sized(px), Modifier.matchParentSize(), radius = 0.dp)
                Column(
                    Modifier.align(Alignment.BottomStart).fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))))
                        .padding(start = 16.dp, end = 16.dp, top = 40.dp, bottom = 16.dp),
                ) {
                    Text(t.title, style = Ts.section, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(t.artists.joinToString { it.name }, style = Ts.button, color = Color.White.copy(alpha = 0.7f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** The carousel's own space while Home loads, so nothing jumps when the covers arrive. */
@Composable
internal fun FeaturedPlaceholder(m: HomeMetrics) {
    val side = (m.width * 0.74f).coerceAtMost(360f)
    Column(Modifier.fillMaxWidth().padding(start = HomeLayout.INSET.dp)) {
        // the header's height: 32 above, the 34 dp play button, 12 below
        Spacer(Modifier.height(78.dp))
        Box(Modifier.size(side.dp).clip(CARD).background(placeholderColor()))
    }
}
