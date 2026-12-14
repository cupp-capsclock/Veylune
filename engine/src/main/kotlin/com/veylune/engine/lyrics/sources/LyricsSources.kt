package com.veylune.engine.lyrics.sources

import com.veylune.engine.YouTubeMusic
import com.veylune.engine.lyrics.LyricsHttp
import com.veylune.engine.lyrics.LyricsSource

/** Every lyrics source Veylune knows, ready to hand to [com.veylune.engine.lyrics.LyricsFinder]. */
object LyricsSources {
    fun all(http: LyricsHttp, youtube: YouTubeMusic): List<LyricsSource> =
        listOf(
            BetterLyricsSource(http),
            BiniLyricsSource(http),
            LrcRedSource(http),
            LrcLibSource(http),
            SimpMusicSource(http),
            UnisonSource(http),
            KuGouSource(http),
            PaxsenixSource(http),
            LyricsPlusSource(http),
            ZemerSource(http),
            YouTubeSubtitlesSource(youtube, http),
            YouTubeMusicLyricsSource(youtube),
        )
}
