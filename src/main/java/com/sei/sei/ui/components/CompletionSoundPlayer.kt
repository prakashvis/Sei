package com.sei.sei.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

class CompletionSoundPlayer(context: Context) {
    private val soundPool: SoundPool
    private val soundId: Int
    private var loaded = false

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(audioAttributes)
            .build()

        soundPool.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) loaded = true
        }

        soundId = soundPool.load(context, com.sei.sei.R.raw.completion_ting, 1)
    }

    fun play() {
        if (loaded) {
            soundPool.play(soundId, 0.7f, 0.7f, 1, 0, 1.0f)
        }
    }

    fun release() {
        soundPool.release()
    }
}

