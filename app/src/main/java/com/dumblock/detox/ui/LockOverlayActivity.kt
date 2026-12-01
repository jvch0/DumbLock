package com.dumblock.detox.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.dumblock.detox.R
import com.dumblock.detox.util.PrefsManager

/**
 * Pantalla de Bloqueo Inmersiva (OLED Black - Plan A Hardcore).
 * Cero botón de cancelar. Solo llamadas, SMS y SOS.
 */
class LockOverlayActivity : Activity() {

    private lateinit var prefsManager: PrefsManager
    private lateinit var tvCountdown: TextView
    private val handler = Handler(Looper.getMainLooper())

    private val countdownRunnable = object : Runnable {
        override fun run() {
            if (!prefsManager.isLocked) {
                finish()
                return
            }

            val remainingMs = prefsManager.getRemainingTimeMs()
            if (remainingMs <= 0) {
                prefsManager.stopLock()
                finish()
                return
            }

            tvCountdown.text = prefsManager.formatRemainingTime()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configuración de visualización sobre pantalla bloqueada
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        setContentView(R.layout.activity_lock_overlay)
        prefsManager = PrefsManager(this)

        tvCountdown = findViewById(R.id.tv_countdown)
        val btnPhone = findViewById<Button>(R.id.btn_action_phone)
        val btnSms = findViewById<Button>(R.id.btn_action_sms)
        val btnSos = findViewById<Button>(R.id.btn_action_emergency)

        // Acción: Abrir marcador telefónico nativo
        btnPhone.setOnClickListener {
            safeLaunch(Intent(Intent.ACTION_DIAL), "No hay aplicación de teléfono disponible")
        }

        // Acción: Abrir aplicación nativa de SMS
        btnSms.setOnClickListener {
            val smsIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_APP_MESSAGING)
            }
            try {
                smsIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(smsIntent)
            } catch (_: Exception) {
                val fallbackIntent = Intent(Intent.ACTION_VIEW).apply {
                    type = "vnd.android-dir/mms-sms"
                }
                safeLaunch(fallbackIntent, "No hay aplicación de SMS disponible")
            }
        }

        // Acción: Llamada directa de auxilio / SOS (911)
        btnSos.setOnClickListener {
            safeLaunch(Intent(Intent.ACTION_DIAL, Uri.parse("tel:911")), "No se pudo abrir emergencia")
        }

        applyImmersiveMode()
    }

    override fun onResume() {
        super.onResume()
        applyImmersiveMode()
        handler.post(countdownRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(countdownRunnable)
    }

    /**
     * Plan A Hardcore: Desactiva por completo el botón físico o gesto de 'Atrás'.
     */
    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        // Enfoque estricto: No hacer nada, no permitir salir
    }

    private fun safeLaunch(intent: Intent, errorMsg: String) {
        try {
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun applyImmersiveMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
        }
    }
}
