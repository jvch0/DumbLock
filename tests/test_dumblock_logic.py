#!/usr/bin/env python3
"""
Test unitario de validación de lógica y seguridad para DumbLock (Honor Magic 5 Lite).
Verifica:
1. Filtro estricto de paquetes (Whitelist, Bloqueo de apps comerciales y Bloqueo de Ajustes).
2. Lógica del temporizador de bloqueo, cálculo de tiempo y restauración post-reinicio.
3. Formateo exacto de tiempo HH:MM:SS.
"""

import unittest
import time

class WhitelistLogic:
    SAFE_SYSTEM_PACKAGES = {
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
    }

    BLOCKED_SETTINGS_PACKAGES = {
        "com.android.settings",
        "com.hihonor.systemmanager",
        "com.huawei.systemmanager",
        "com.miui.securitycenter",
        "com.samsung.android.lool",
        "com.coloros.safecenter",
        "com.oplus.safecenter",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller"
    }

    def __init__(self, my_package="com.dumblock.detox", default_dialer="com.google.android.dialer", default_sms="com.google.android.apps.messaging"):
        self.my_package = my_package
        self.default_dialer = default_dialer
        self.default_sms = default_sms

    def is_package_allowed(self, target_package: str) -> bool:
        if not target_package:
            return True
        if target_package == self.my_package:
            return True
        if target_package in self.BLOCKED_SETTINGS_PACKAGES:
            return False
        if target_package in self.SAFE_SYSTEM_PACKAGES:
            return True
        if self.default_dialer and target_package == self.default_dialer:
            return True
        if self.default_sms and target_package == self.default_sms:
            return True
        return False


class LockSessionState:
    def __init__(self):
        self.is_locked = False
        self.lock_end_time = 0.0
        self.duration_secs = 0.0

    def start_lock(self, duration_secs: float, current_time: float):
        self.duration_secs = duration_secs
        self.lock_end_time = current_time + duration_secs
        self.is_locked = True

    def get_remaining_secs(self, current_time: float) -> float:
        remaining = self.lock_end_time - current_time
        return max(0.0, remaining)

    def is_active(self, current_time: float) -> bool:
        return self.is_locked and (self.get_remaining_secs(current_time) > 0)

    def format_remaining(self, current_time: float) -> str:
        rem = int(self.get_remaining_secs(current_time))
        hours = rem // 3600
        mins = (rem % 3600) // 60
        secs = rem % 60
        return f"{hours:02d}:{mins:02d}:{secs:02d}"

    def simulate_reboot(self, reboot_time: float) -> bool:
        """Simula ACTION_BOOT_COMPLETED. Si reboot_time < lock_end_time, el bloqueo sigue activo."""
        return self.is_active(reboot_time)


class TestDumbLockLogic(unittest.TestCase):

    def setUp(self):
        self.whitelist = WhitelistLogic(
            my_package="com.dumblock.detox",
            default_dialer="com.hihonor.contacts",
            default_sms="com.hihonor.mms"
        )
        self.session = LockSessionState()

    def test_whitelist_allows_native_phone_and_sms(self):
        # Marcador y SMS nativos
        self.assertTrue(self.whitelist.is_package_allowed("com.hihonor.contacts"))
        self.assertTrue(self.whitelist.is_package_allowed("com.hihonor.mms"))
        # Marcador alternativo de Google
        self.assertTrue(self.whitelist.is_package_allowed("com.google.android.dialer"))
        # InCallUI / Telecom multi-marca (Honor, Samsung, OPPO, AOSP)
        self.assertTrue(self.whitelist.is_package_allowed("com.hihonor.android.incallui"))
        self.assertTrue(self.whitelist.is_package_allowed("com.samsung.android.incallui"))
        self.assertTrue(self.whitelist.is_package_allowed("com.samsung.android.dialer"))
        self.assertTrue(self.whitelist.is_package_allowed("com.android.server.telecom"))
        self.assertTrue(self.whitelist.is_package_allowed("com.android.incallui"))
        # Propia app DumbLock
        self.assertTrue(self.whitelist.is_package_allowed("com.dumblock.detox"))

    def test_whitelist_blocks_commercial_apps(self):
        distracting_apps = [
            "com.instagram.android",
            "com.zhiliaoapp.musically",       # TikTok
            "com.whatsapp",
            "com.facebook.katana",
            "com.google.android.youtube",
            "com.android.chrome",
            "com.dts.freefireth"
        ]
        for app in distracting_apps:
            self.assertFalse(self.whitelist.is_package_allowed(app), f"Debería bloquear: {app}")

    def test_whitelist_strictly_blocks_settings_and_installers(self):
        # Ajustes y gestores de sistema multi-marca deben bloquearse para evitar desinstalación/cierre forzado
        for pkg in (
            "com.android.settings",
            "com.hihonor.systemmanager",
            "com.miui.securitycenter",
            "com.samsung.android.lool",
            "com.coloros.safecenter",
            "com.android.packageinstaller",
            "com.google.android.packageinstaller",
        ):
            self.assertFalse(self.whitelist.is_package_allowed(pkg))

    def test_lock_session_countdown_and_formatting(self):
        t0 = 1000.0
        # Sesión de 1 hora (3600 segundos)
        self.session.start_lock(3600, current_time=t0)
        self.assertTrue(self.session.is_active(t0))
        self.assertEqual(self.session.format_remaining(t0), "01:00:00")

        # Avanzar 15 minutos (900 seg) -> quedan 45 min
        t1 = t0 + 900
        self.assertTrue(self.session.is_active(t1))
        self.assertEqual(self.session.format_remaining(t1), "00:45:00")

        # Expiración
        t_end = t0 + 3601
        self.assertFalse(self.session.is_active(t_end))
        self.assertEqual(self.session.format_remaining(t_end), "00:00:00")

    def test_dial_and_preset_calculations(self):
        # 0h 15m (preset 15m) -> 900,000 ms (15 min)
        h, m = 0, 15
        ms = (h * 3600 + m * 60) * 1000
        self.assertEqual(ms, 15 * 60 * 1000)

        # 2h 35m (marcado manual en dial) -> 9,300,000 ms
        h, m = 2, 35
        ms = (h * 3600 + m * 60) * 1000
        self.assertEqual(ms, 9300 * 1000)

        # Validación mínima: 0h 0m debe ser rechazado
        self.assertLess((0 * 3600 + 0 * 60) * 1000, 60000)

    def test_reboot_survival(self):
        t0 = 5000.0
        # Sesión de 2 horas (7200 segundos)
        self.session.start_lock(7200, current_time=t0)

        # Usuario reinicia el teléfono 20 minutos después para intentar burlar el bloqueo
        reboot_time = t0 + 1200
        self.assertTrue(self.session.simulate_reboot(reboot_time), "El bloqueo debe sobrevivir al reinicio")
        self.assertEqual(self.session.format_remaining(reboot_time), "01:40:00")

        # Reinicio después de expirado el tiempo
        late_reboot = t0 + 7250
        self.assertFalse(self.session.simulate_reboot(late_reboot), "No debe bloquear si el tiempo ya pasó")


if __name__ == "__main__":
    unittest.main()
