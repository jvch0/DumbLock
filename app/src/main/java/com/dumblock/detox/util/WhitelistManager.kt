package com.dumblock.detox.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Telephony

/**
 * Gestor dinámico de lista blanca.
 * Detecta y autoriza de forma transparente las aplicaciones nativas de llamadas y SMS de Honor/Google.
 */
object WhitelistManager {

    // Paquetes del sistema que NUNCA deben bloquearse para no colgar el sistema o impedir llamadas entrantes
    private val SAFE_SYSTEM_PACKAGES = setOf(
        "com.android.systemui",
        "com.android.incallui",
        "com.android.server.telecom",
        "com.hihonor.android.incallui",
        "com.samsung.android.incallui",
        "com.samsung.android.dialer",
        "com.oplus.dialer",
        "com.android.dialer",
        "com.android.phone",
        "com.hihonor.contacts",
        "com.google.android.dialer",
        "com.android.emergency"
    )

    // Paquetes que SIEMPRE deben bloquearse durante el bloqueo estricto (Ajustes e Instaladores)
    val BLOCKED_SETTINGS_PACKAGES = setOf(
        "com.android.settings",
        "com.hihonor.systemmanager",
        "com.huawei.systemmanager",
        "com.miui.securitycenter",
        "com.samsung.android.lool",
        "com.coloros.safecenter",
        "com.oplus.safecenter",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller"
    )

    fun getDefaultDialerPackage(context: Context): String? {
        val intent = Intent(Intent.ACTION_DIAL)
        val resolveInfo = context.packageManager.resolveActivity(
            intent,
            PackageManager.MATCH_DEFAULT_ONLY
        )
        return resolveInfo?.activityInfo?.packageName
    }

    fun getDefaultSmsPackage(context: Context): String? {
        return Telephony.Sms.getDefaultSmsPackage(context)
    }

    /**
     * Evalúa si un paquete tiene autorización para permanecer visible en pantalla.
     */
    fun isPackageAllowed(context: Context, targetPackage: String?): Boolean {
        if (targetPackage == null || targetPackage.isEmpty()) return true

        // Nuestra propia app siempre tiene permiso
        if (targetPackage == context.packageName) return true

        // Ajustes y desinstaladores están estrictamente prohibidos durante la sesión activa
        if (BLOCKED_SETTINGS_PACKAGES.contains(targetPackage)) return false

        // Paquetes críticos de llamadas entrantes e interfaz de sistema
        if (SAFE_SYSTEM_PACKAGES.contains(targetPackage)) return true

        // Marcador nativo resuelto en el teléfono
        val defaultDialer = getDefaultDialerPackage(context)
        if (defaultDialer != null && targetPackage == defaultDialer) return true

        // Aplicación nativa de SMS resuelta en el teléfono
        val defaultSms = getDefaultSmsPackage(context)
        if (defaultSms != null && targetPackage == defaultSms) return true

        // Cualquier otra app (Instagram, TikTok, WhatsApp, Chrome, Juegos, etc.) queda bloqueada
        return false
    }
}
