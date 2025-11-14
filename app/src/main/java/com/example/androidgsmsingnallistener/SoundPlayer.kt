package com.example.androidgsmsingnallistener

import android.content.Context
import android.media.SoundPool
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

class SoundPlayer(context: Context) {

    private val soundPool: SoundPool = SoundPool.Builder().setMaxStreams(1).build()
    private val alertSoundId: Int
    private var soundJob: Job? = null
    private val signalLevel = AtomicInteger(0)

    init {
        val resId = context.resources.getIdentifier("alert_sound", "raw", context.packageName)
        alertSoundId = if (resId != 0) soundPool.load(context, resId, 1) else 0
    }

    fun playSoundForSignalLevel(level: Int) {
        signalLevel.set(level)

        if (alertSoundId == 0) return

        if (level > 0) {
            if (soundJob?.isActive != true) {
                startSoundLoop()
            }
        } else {
            soundJob?.cancel()
            soundJob = null
        }
    }

    private fun startSoundLoop() {
        soundJob = CoroutineScope(Dispatchers.Default).launch {
            while (isActive) {
                val currentLevel = signalLevel.get()
                if (currentLevel == 0) {
                    break
                }

                val delayMs = if (currentLevel > 1) {
                    val minDelay = 333L
                    val maxDelay = 2000L
                    val levelRange = 9
                    val delayRange = maxDelay - minDelay
                    maxDelay - ((currentLevel - 1) * delayRange / levelRange)
                } else {
                    2000L
                }

                soundPool.play(alertSoundId, 1f, 1f, 1, 0, 1f)
                delay(delayMs)
            }
        }
    }

    fun release() {
        soundJob?.cancel()
        soundPool.release()
    }
}
