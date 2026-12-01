package com.dumblock.detox.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast
import com.dumblock.detox.R
import com.dumblock.detox.service.AppBlockerAccessibilityService
import com.dumblock.detox.service.LockForegroundService
import com.dumblock.detox.util.MagicOSHelper
import com.dumblock.detox.util.PrefsManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Pantalla Principal: Configuración de la sesión de desintoxicación digital con Dial y Presets.
 */
class MainActivity : Activity() {

    private lateinit var prefsManager: PrefsManager
    private var selectedDurationMs: Long = 3600000L // 1 hora por defecto

    private lateinit var btnPermAccessibility: Button
    private lateinit var btnPermRestricted: Button
    private lateinit var btnPermOverlay: Button
    private lateinit var btnPermBattery: Button
    private lateinit var timePicker: TimePicker
    private lateinit var tvSelectedDuration: TextView
    private lateinit var tvUnlockTime: TextView
    private lateinit var btnStartLock: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        prefsManager = PrefsManager(this)

        // Si ya hay un bloqueo activo, saltar directo a la pantalla de bloqueo
        if (prefsManager.isLocked) {
            startActivity(Intent(this, LockOverlayActivity::class.java))
            finish()
            return
        }

        initViews()
        setupTimePicker()
        setupPresetListeners()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        updatePermissionButtonsState()
    }

    private fun initViews() {
        btnPermAccessibility = findViewById(R.id.btn_perm_accessibility)
        btnPermRestricted = findViewById(R.id.btn_perm_restricted)
        btnPermOverlay = findViewById(R.id.btn_perm_overlay)
        btnPermBattery = findViewById(R.id.btn_perm_battery)
        timePicker = findViewById(R.id.time_picker_dial)
        tvSelectedDuration = findViewById(R.id.tv_selected_duration)
        tvUnlockTime = findViewById(R.id.tv_unlock_time)
        btnStartLock = findViewById(R.id.btn_start_lock)
    }

    private fun setupTimePicker() {
        timePicker.setIs24HourView(true)
        // 1 hora 00 minutos por defecto
        timePicker.hour = 1
        timePicker.minute = 0
        updateDurationDisplay(1, 0)

        timePicker.setOnTimeChangedListener { _, hourOfDay, minute ->
            updateDurationDisplay(hourOfDay, minute)
        }
    }

    private fun updateDurationDisplay(hours: Int, minutes: Int) {
        selectedDurationMs = (hours * 3600L + minutes * 60L) * 1000L

        val durationLabel = when {
            hours > 0 && minutes > 0 -> "${hours} hora${if (hours > 1) "s" else ""} y ${minutes} min"
            hours > 0 -> "${hours} hora${if (hours > 1) "s" else ""}"
            minutes > 0 -> "${minutes} minutos"
            else -> "0 minutos (Selecciona un tiempo)"
        }
        tvSelectedDuration.text = "⏱️ Duración: $durationLabel"

        if (selectedDurationMs > 0) {
            val unlockCal = Calendar.getInstance().apply {
                add(Calendar.MILLISECOND, selectedDurationMs.toInt())
            }
            val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
            tvUnlockTime.text = "El teléfono se liberará a las ${formatter.format(unlockCal.time)}"
        } else {
            tvUnlockTime.text = "Ajusta las manecillas del dial o elige un botón rápido"
        }
    }

    private fun setupPresetListeners() {
        val presets = mapOf(
            R.id.btn_preset_15m to (0 to 15),
            R.id.btn_preset_25m to (0 to 25),
            R.id.btn_preset_45m to (0 to 45),
            R.id.btn_preset_1h to (1 to 0),
            R.id.btn_preset_2h to (2 to 0),
            R.id.btn_preset_4h to (4 to 0)
        )

        for ((btnId, pair) in presets) {
            findViewById<Button>(btnId).setOnClickListener {
                timePicker.hour = pair.first
                timePicker.minute = pair.second
                updateDurationDisplay(pair.first, pair.second)
            }
        }
    }

    private fun setupListeners() {
        // Atajos de permisos
        btnPermAccessibility.setOnClickListener {
            MagicOSHelper.openAccessibilitySettings(this)
        }

        btnPermRestricted.setOnClickListener {
            Toast.makeText(
                this,
                "Toca ⋮ arriba a la derecha -> 'Permitir ajustes restringidos'",
                Toast.LENGTH_LONG
            ).show()
            MagicOSHelper.openAppInfoSettings(this)
        }

        btnPermOverlay.setOnClickListener {
            MagicOSHelper.openOverlaySettings(this)
        }

        btnPermBattery.setOnClickListener {
            MagicOSHelper.openBatteryProtection(this)
        }

        // Iniciar Bloqueo Estricto
        btnStartLock.setOnClickListener {
            if (selectedDurationMs < 60_000L) {
                Toast.makeText(this, "⚠️ Selecciona al menos 1 minuto en el dial", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!MagicOSHelper.isAccessibilityEnabled(this, AppBlockerAccessibilityService::class.java)) {
                Toast.makeText(this, "⚠️ Activa el Centinela de Accesibilidad primero", Toast.LENGTH_LONG).show()
                MagicOSHelper.openAccessibilitySettings(this)
                return@setOnClickListener
            }

            if (!MagicOSHelper.canDrawOverlays(this)) {
                Toast.makeText(this, "⚠️ Activa el permiso de superposición en pantalla", Toast.LENGTH_LONG).show()
                MagicOSHelper.openOverlaySettings(this)
                return@setOnClickListener
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
            }

            // Iniciar bloqueo persistente
            prefsManager.startLock(selectedDurationMs)
            LockForegroundService.start(this)

            val overlayIntent = Intent(this, LockOverlayActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            startActivity(overlayIntent)
            finish()
        }
    }

    private fun updatePermissionButtonsState() {
        val hasAccessibility = MagicOSHelper.isAccessibilityEnabled(this, AppBlockerAccessibilityService::class.java)
        btnPermAccessibility.text = if (hasAccessibility) "✅ 1. Accesibilidad: CONCEDIDO" else "❌ 1. Activar Accesibilidad"

        btnPermRestricted.visibility =
            if (!hasAccessibility && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) View.VISIBLE else View.GONE

        val hasOverlay = MagicOSHelper.canDrawOverlays(this)
        btnPermOverlay.text = if (hasOverlay) "✅ 2. Superposición: CONCEDIDO" else "❌ 2. Permitir Superposición"

        val isBatteryIgnored = MagicOSHelper.isIgnoringBatteryOptimizations(this)
        btnPermBattery.text = if (isBatteryIgnored) "✅ 3. Batería: PROTEGIDA" else "⚙️ 3. Permitir Batería (2do Plano)"
    }
}
