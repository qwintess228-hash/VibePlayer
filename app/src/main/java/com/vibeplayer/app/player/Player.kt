package com.vibeplayer.app.player

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.vibeplayer.app.data.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object Player {
    private var mp: MediaPlayer? = null
    private var queue: List<Track> = emptyList()
    private var index = 0
    private var prepared = false

    private val _current = MutableStateFlow<Track?>(null)
    val current: StateFlow<Track?> = _current
    private val _playing = MutableStateFlow(false)
    val playing: StateFlow<Boolean> = _playing

    fun play(list: List<Track>, i: Int) {
        if (list.isEmpty() || i < 0 || i >= list.size) return
        queue = list
        index = i
        start(list[i])
    }

    private fun start(t: Track) {
        release()
        _current.value = t
        if (t.preview.isBlank()) return
        val p = MediaPlayer()
        mp = p
        prepared = false
        p.setAudioAttributes(
            AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .build()
        )
        p.setOnPreparedListener { player ->
            prepared = true
            player.start()
            _playing.value = true
        }
        p.setOnCompletionListener { next() }
        p.setOnErrorListener { _, _, _ ->
            _playing.value = false
            true
        }
        try {
            p.setDataSource(t.preview)
            p.prepareAsync()
        } catch (e: Exception) {
            _playing.value = false
        }
    }

    private fun release() {
        try {
            mp?.release()
        } catch (e: Exception) {
            // ignore
        }
        mp = null
        prepared = false
        _playing.value = false
    }

    fun toggle() {
        val p = mp ?: return
        if (!prepared) return
        if (p.isPlaying) {
            p.pause()
            _playing.value = false
        } else {
            p.start()
            _playing.value = true
        }
    }

    fun next() {
        if (queue.isEmpty()) return
        index = (index + 1) % queue.size
        start(queue[index])
    }

    fun prev() {
        if (queue.isEmpty()) return
        index = (index - 1 + queue.size) % queue.size
        start(queue[index])
    }

    fun position(): Int {
        val p = mp
        if (p == null || !prepared) return 0
        return try {
            p.currentPosition
        } catch (e: Exception) {
            0
        }
    }

    fun duration(): Int {
        val p = mp
        if (p == null || !prepared) return 0
        return try {
            p.duration
        } catch (e: Exception) {
            0
        }
    }

    fun seekTo(ms: Int) {
        val p = mp
        if (p != null && prepared) p.seekTo(ms)
    }
}
