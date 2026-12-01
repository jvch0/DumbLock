package com.dumblock.detox.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import com.dumblock.detox.R
import com.dumblock.detox.ui.LockOverlayActivity
import com.dumblock.detox.util.PrefsManager

/**
 * Servicio en primer plano que mantiene despierto el temporizador y asegura
 * la inmunidad frente al cierre de procesos de Android.
 */
class LockForegroundService : Service() {

    private lateinit var prefsManager: PrefsManager
    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = false

    companion object {
        const val CHANNEL_ID = "dumblock_focus_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START_LOCK = "com.dumblock.detox.START_LOCK"
        const val ACTION_STOP_LOCK = "com.dumblock.detox.STOP_LOCK"

        fun start(context: Context) {
            val intent = Intent(context, LockForegroundService::class.java).apply {
                action = ACTION_START_LOCK
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    private val tickerRunnable = object : Runnable {
        override fun run() {
            if (!prefsManager.isLocked) {
                stopSelf()
                return
            }

            val remainingMs = prefsManager.getRemainingTimeMs()
            if (remainingMs <= 0) {
                prefsManager.stopLock()
                updateNotification("¡Sesión finalizada! Teléfono desbloqueado.")
                stopForeground(false)
                stopSelf()
                return
            }

            updateNotification("Tiempo restante: ${prefsManager.formatRemainingTime()}")
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate() {
        super.onCreate()
        prefsManager = PrefsManager(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_START_LOCK && !isRunning) {
            isRunning = true
            startForeground(NOTIFICATION_ID, buildNotification("Iniciando bloqueo estricto..."))
            handler.post(tickerRunnable)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(tickerRunnable)
        isRunning = false
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Temporizador de Bloqueo DumbLock",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Muestra el estado activo de la sesión de desintoxicación digital"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(text: String): Notification {
        val overlayIntent = Intent(this, LockOverlayActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            overlayIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        return builder
            .setContentTitle("📵 DumbLock Activo (Hardcore)")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(text: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, buildNotification(text))
    }
}
