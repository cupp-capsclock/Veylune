package com.veylune.music.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import com.veylune.music.R

/**
 * Veylune's start chime: an original soft pad swell with four digital bells (res/raw/veylune_startup.ogg, about 2.2 s), played
 * once per process together with the logo's first step.
 *
 * It never takes audio focus (sonification usage, played through a [SoundPool]) so music that is already playing keeps
 * playing, and it stays silent when music is active, the ringer is silent or vibrate, or the music volume is 0.
 * Every call is wrapped: if the sound cannot load or play, the splash goes on exactly as without it.
 */
object StartupChime {
    private const val VOLUME = 0.55f

    private var pool: SoundPool? = null
    private var soundId = 0
    private var loaded = false
    private var wantsPlay = false
    private var audio: AudioManager? = null

    /** Starts loading the sound; does nothing when it must stay silent. */
    @Synchronized
    fun prepare(context: Context) {
        if (pool != null) return
        runCatching {
            val am = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            audio = am
            if (!allowed(am)) return
            val attrs =
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            val p = SoundPool.Builder().setMaxStreams(1).setAudioAttributes(attrs).build()
            p.setOnLoadCompleteListener { sp, id, status ->
                synchronized(this) {
                    loaded = status == 0
                    if (loaded && wantsPlay) start(sp, id)
                }
            }
            soundId = p.load(context.applicationContext, R.raw.veylune_startup, 1)
            pool = p
        }
    }

    /** Plays the chime once, as soon as it is loaded (at once when it already is). */
    @Synchronized
    fun play() {
        val p = pool ?: return
        if (wantsPlay) return
        wantsPlay = true
        if (loaded) start(p, soundId)
    }

    @Synchronized
    fun release() {
        // the chime is 2.2 s long and the splash about 1.5 s: let the tail ring out before the pool goes
        val p = pool ?: return
        pool = null
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ runCatching { p.release() } }, 2_000L)
    }

    private fun start(p: SoundPool, id: Int) {
        runCatching {
            // checked again: music may have started, or the phone been muted, while the sound loaded
            if (audio?.let { allowed(it) } == false) return
            p.play(id, VOLUME, VOLUME, 1, 0, 1f)
        }
    }

    private fun allowed(am: AudioManager): Boolean =
        !am.isMusicActive &&
            am.ringerMode == AudioManager.RINGER_MODE_NORMAL &&
            am.getStreamVolume(AudioManager.STREAM_MUSIC) > 0
}
