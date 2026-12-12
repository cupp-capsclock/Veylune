package com.veylune.music.ui.screens.pages

import com.veylune.music.core.feature.Feature
import com.veylune.music.core.feature.FeatureScreen

/** Sub-pages of artists (more, library songs, library albums); album, artist and playlist pages use their routes. */
object PagesFeature : Feature {
    override val id = "pages"

    override fun screens(): Map<String, FeatureScreen> = ArtistSubPages.all

    override fun onAppStart(context: android.content.Context, graph: com.veylune.music.AppGraph) {
        com.veylune.music.feature.sync.SyncHooks.aliases = AliasStoreImpl(graph.prefs)
    }
}
