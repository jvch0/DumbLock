package com.dumblock.detox.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dumblock.detox.service.LockForegroundService
import com.dumblock.detox.ui.LockOverlayActivity
import com.dumblock.detox.util.PrefsManager

/**
 * Receptor de Inicio del Dispositivo:
 * Garantiza que si el usuario reinicia el teléfono a propósito para eludir el bloqueo,
 * la pantalla de bloqueo y el servicio se reanuden inmediatamente si el tiempo no ha expirado.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action
        if (action == Intent.ACTION_BOOT_COMPLETED || action == "android.intent.action.QUICKBOOT_POWERON") {
            val prefsManager = PrefsManager(context)
            if (prefsManager.isLocked) {
                // Reanudar servicio persistente
                LockForegroundService.start(context)

                // Levantar de inmediato la pantalla de bloqueo si el permiso de superposición lo permite
                try {
                    val lockIntent = Intent(context, LockOverlayActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    }
                    context.startActivity(lockIntent)
                } catch (_: Exception) {
                    // En Android 10+ si falla el lanzamiento directo, el servicio en primer plano y accesibilidad actúan al encender pantalla
                }
            }
        }
    }
}
