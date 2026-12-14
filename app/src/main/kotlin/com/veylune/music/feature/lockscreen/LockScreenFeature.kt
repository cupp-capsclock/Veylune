package com.veylune.music.feature.lockscreen

import android.content.Context
import com.veylune.music.AppGraph
import com.veylune.music.core.feature.Feature

/** Lyrics on the lock screen (spec 17). */
object LockScreenFeature : Feature {
    override val id = "lockscreen"

    override fun onAppStart(context: Context, graph: AppGraph) {
        LockScreenLyrics.start(context)
    }
}
