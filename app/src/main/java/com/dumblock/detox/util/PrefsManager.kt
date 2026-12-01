package com.dumblock.detox.util

import android.content.Context
import android.content.SharedPreferences

/**
 * Gestor de persistencia en disco del estado de bloqueo.
 * Resistente a reinicios y cierres de la app.
 */
class PrefsManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("dumblock_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_IS_LOCKED = "is_locked"
        private const val KEY_END_TIME = "end_time"
        private const val KEY_DURATION_MS = "duration_ms"
    }

    var isLocked: Boolean
        get() = prefs.getBoolean(KEY_IS_LOCKED, false) && (getRemainingTimeMs() > 0)
        set(value) = prefs.edit().putBoolean(KEY_IS_LOCKED, value).apply()

    var lockEndTime: Long
        get() = prefs.getLong(KEY_END_TIME, 0L)
        set(value) = prefs.edit().putLong(KEY_END_TIME, value).apply()

    var durationMs: Long
        get() = prefs.getLong(KEY_DURATION_MS, 3600000L) // 1h default
        set(value) = prefs.edit().putLong(KEY_DURATION_MS, value).apply()

    fun startLock(duration: Long) {
        val now = System.currentTimeMillis()
        lockEndTime = now + duration
        durationMs = duration
        isLocked = true
    }

    fun stopLock() {
        isLocked = false
        lockEndTime = 0L
    }

    fun getRemainingTimeMs(): Long {
        val remaining = lockEndTime - System.currentTimeMillis()
        return if (remaining > 0) remaining else 0L
    }

    fun formatRemainingTime(): String {
        val totalSecs = getRemainingTimeMs() / 1000
        val hours = totalSecs / 3600
        val mins = (totalSecs % 3600) / 60
        val secs = totalSecs % 60
        return String.format("%02d:%02d:%02d", hours, mins, secs)
    }
}
