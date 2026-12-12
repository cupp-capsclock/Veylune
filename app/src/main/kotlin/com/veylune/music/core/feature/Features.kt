package com.veylune.music.core.feature

/**
 * Every feature of the app. Add your feature object here (one line); the order matters for audio processors and for
 * Home sections.
 */
object Features {
    val all: List<Feature> by lazy {
        listOf<Feature>(
            // feature objects are listed here
            com.veylune.music.feature.performance.PerfFeature,
            com.veylune.music.feature.library.LibraryFeature,
            com.veylune.music.feature.account.AccountFeature,
            com.veylune.music.feature.explore.ExploreFeature,
            com.veylune.music.ui.screens.home.HomeFeature,
            com.veylune.music.ui.screens.pages.PagesFeature,
            com.veylune.music.feature.podcasts.PodcastsFeature,
            com.veylune.music.feature.you.YouFeature,
            com.veylune.music.feature.sound.SoundFeature,
            com.veylune.music.feature.playback.PlaybackFeature,
            com.veylune.music.feature.spotify.SpotifyFeature,
            com.veylune.music.feature.canvas.CanvasFeature,
            com.veylune.music.feature.ambient.AmbientFeature,
            com.veylune.music.feature.imports.ImportsFeature,
            com.veylune.music.feature.sync.SyncFeature,
            com.veylune.music.feature.appearance.AppearanceFeature,
            com.veylune.music.feature.about.AboutFeature,
            com.veylune.music.feature.about.CrashFeature,
            com.veylune.music.feature.poster.PosterFeature,
            com.veylune.music.feature.share.ShareFeature,
            com.veylune.music.feature.widget.WidgetFeature,
            com.veylune.music.feature.recognition.RecognitionFeature,
            com.veylune.music.feature.update.UpdateFeature,
            com.veylune.music.feature.lyrics.LyricsFeature,
            com.veylune.music.feature.chord.ChordFeature,
            com.veylune.music.feature.island.IslandFeature,
            com.veylune.music.feature.lockscreen.LockScreenFeature,
            com.veylune.music.feature.temu.TemuFeature,
            com.veylune.music.feature.live.LiveFeature,
            com.veylune.music.feature.account.veylune.VeyluneAccountFeature,
            com.veylune.music.feature.seal.SealFeature,
        )
    }

    fun settingsPages(): List<SettingsPage> = all.flatMap { it.settingsPages() }.sortedWith(compareBy({ it.group.ordinal }, { it.order }))

    fun screen(id: String): FeatureScreen? = all.firstNotNullOfOrNull { it.screens()[id] }

    fun playerActions(): List<PlayerAction> = all.flatMap { it.playerActions() }

    fun playerPlugins(): List<PlayerPlugin> = all.mapNotNull { it.playerPlugin() }

    fun homeSections(): List<HomeSection> = all.flatMap { it.homeSections() }
}
