package com.veylune.music.core.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SongEntity::class,
        ArtistEntity::class,
        AlbumEntity::class,
        PlaylistEntity::class,
        PlaylistSongEntity::class,
        PlayEventEntity::class,
        SearchQueryEntity::class,
        LyricsEntity::class,
        LyricsPreviousEntity::class,
        LyricsPickEntity::class,
        DownloadEntity::class,
        FormatEntity::class,
        LocalFileEntity::class,
        CachedSongEntity::class,
        PinEntity::class,
        PodcastEntity::class,
        RecognitionEntity::class,
        SongRemoteEntity::class,
        ArtistExtraEntity::class,
        AlbumSongEntity::class,
        RelatedSongEntity::class,
        PlayRemovalEntity::class,
        PlaylistRemoteEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class VeyluneDatabase : RoomDatabase() {
    abstract fun songs(): SongDao

    abstract fun artists(): ArtistDao

    abstract fun albums(): AlbumDao

    abstract fun playlists(): PlaylistDao

    abstract fun history(): HistoryDao

    abstract fun searches(): SearchDao

    abstract fun lyrics(): LyricsDao

    abstract fun downloads(): DownloadDao

    abstract fun formats(): FormatDao

    /** Reads and merges for the PC sync and the playlist imports (feature/sync). */
    abstract fun sync(): com.veylune.music.feature.sync.SyncDao

    abstract fun localFiles(): LocalFileDao

    abstract fun pins(): PinDao

    abstract fun podcasts(): PodcastDao

    abstract fun recognitions(): RecognitionDao

    /** Reads and merges of "Pindahkan dari Auralys" over the existing tables (feature/backup; no schema change). */
    abstract fun migrate(): com.veylune.music.feature.backup.MigrateDao

    /** Reads, change marks and merges of the Akun Veylune backup over the existing tables (no schema change). */
    abstract fun cloud(): com.veylune.music.feature.account.veylune.CloudDao
    // YouTube account sync, Home, You tab, album/artist pages, podcasts (DAOs live next to those features)
    abstract fun ytAccount(): com.veylune.music.feature.account.AccountDao

    abstract fun ytYou(): com.veylune.music.feature.you.YouDao

    abstract fun ytHome(): com.veylune.music.ui.screens.home.HomeDao

    abstract fun ytPages(): com.veylune.music.ui.screens.pages.PagesDao

    abstract fun ytPodcasts(): com.veylune.music.feature.podcasts.PodcastDao

    companion object {
        /** The database file in the app's databases folder (a fresh install since the rename to Veylune). */
        const val FILE_NAME = "veylune.db"

        fun open(context: Context): VeyluneDatabase =
            Room.databaseBuilder(context, VeyluneDatabase::class.java, FILE_NAME)
                // nothing is released yet; from the first public build on, every schema change needs a migration
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
