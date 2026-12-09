package com.bijoy71.ime

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

data class KeyFeedbackConfig(
    val profile: String,
    val pitch: Float,
    val vibrationMs: Long
)

class PerKeyHapticAudio(
    private val context: Context,
    private val soundEnabled: Boolean,
    private val defaultProfile: String,
    private val defaultVolume: Float,
    private val hapticEnabled: Boolean,
    private val defaultVibrationMs: Long
) {
    private val perKeyOverrides: Map<String, KeyFeedbackConfig> = mapOf(
        "space" to KeyFeedbackConfig(profile = "mechanical", pitch = 0.72f, vibrationMs = 24L),
        "enter" to KeyFeedbackConfig(profile = "mechanical", pitch = 0.85f, vibrationMs = 28L),
        "backspace" to KeyFeedbackConfig(profile = "soft-pop", pitch = 0.90f, vibrationMs = 22L)
    )

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vm.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    fun triggerKey(keyId: String) {
        val override = perKeyOverrides[keyId]
        val vibMs = if (hapticEnabled) override?.vibrationMs ?: defaultVibrationMs else 0L
        val profile = if (soundEnabled) override?.profile ?: defaultProfile else "silent"
        val pitch = override?.pitch ?: 1.0f

        if (vibMs > 0L && vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(vibMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(vibMs)
            }
        }

        if (profile != "silent" && defaultVolume > 0f) {
            val resId = context.resources.getIdentifier("key_${profile.replace("-", "_")}", "raw", context.packageName)
            if (resId != 0) {
                val sampleId = soundPool.load(context, resId, 1)
                soundPool.setOnLoadCompleteListener { pool, id, status ->
                    if (status == 0 && id == sampleId) {
                        pool.play(id, defaultVolume, defaultVolume, 1, 0, pitch)
                    }
                }
            }
        }
    }

    fun release() {
        soundPool.release()
    }
}
