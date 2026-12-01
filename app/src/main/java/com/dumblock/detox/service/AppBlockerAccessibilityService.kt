package com.dumblock.detox.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.dumblock.detox.ui.LockOverlayActivity
import com.dumblock.detox.util.PrefsManager
import com.dumblock.detox.util.WhitelistManager

/**
 * Centinela de Accesibilidad:
 * Intercepta los cambios de ventana en milisegundos y bloquea cualquier
 * aplicación no autorizada (redes sociales, ajustes, juegos, etc.).
 */
class AppBlockerAccessibilityService : AccessibilityService() {

    private lateinit var prefsManager: PrefsManager

    override fun onCreate() {
        super.onCreate()
        prefsManager = PrefsManager(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return
        }

        // Si no hay bloqueo activo o ya expiró el tiempo, no interferir
        if (!prefsManager.isLocked) {
            return
        }

        val packageName = event.packageName?.toString() ?: return

        // Evaluar con el gestor dinámico de lista blanca
        if (!WhitelistManager.isPackageAllowed(this, packageName)) {
            // 1. Redirigir inmediatamente a la pantalla de bloqueo negro OLED
            val lockIntent = Intent(this, LockOverlayActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
            }
            startActivity(lockIntent)

            // 2. Si el usuario intentó forzar la entrada a Ajustes del sistema, mandamos acción HOME
            if (WhitelistManager.BLOCKED_SETTINGS_PACKAGES.contains(packageName)) {
                performGlobalAction(GLOBAL_ACTION_HOME)
            }
        }
    }

    override fun onInterrupt() {
        // Callback requerido por la API de Android
    }
}
