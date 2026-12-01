# 📵 DumbLock: Modo Dumbphone Estricto para Honor Magic 5 Lite

> **Tipo:** Aplicación Nativa Android (Kotlin / Minimalista)  
> **Dispositivo:** Honor Magic 5 Lite (MagicOS / Snapdragon 695)  
> **Estado:** En desarrollo activo (Modo Ponytail)  
> **Ubicación del Código:** `~/Escritorio/Segundo_Cerebro/02_Proyectos/DumbLock_Honor`

---

## 🎯 Objetivo y Filosofía
Romper la adicción y el uso compulsivo del smartphone bloqueando por completo todas las aplicaciones instaladas durante un periodo definido por el usuario (Plan A: Hardcore / Cero botón de cancelar).

**Únicas excepciones permitidas:**
1. **Llamadas telefónicas nativas:** Marcador por defecto y pantalla de llamadas entrantes de Honor.
2. **Mensajería SMS nativa:** Aplicación de SMS por defecto.
3. **Emergencias:** Llamadas directas al 911 / 112 / ECU911.

---

## 📍 ¿En qué paso estoy?
- [x] Plan de arquitectura aprobado por el usuario (Plan A: Irreversible, Vía cable USB, solo Teléfono + SMS nativo, modo Ponytail).
- [x] Registro del proyecto en el Segundo Cerebro y `Proyectos_Registrados.md`.
- [x] Implementación completa del código nativo Android en modo Ponytail (cero bloatware).
- [x] Test unitario de validación de lógica crítica (5/5 tests superados al 100%).
- [x] Compilación y empaquetado del APK nativo (`DumbLock_Honor.apk`, 1.5 MB).
- [x] Creación del script de instalación y concesión automática de permisos por ADB (`instalar_honor.sh`).
- [x] Incorporación del Dial interactivo (`TimePicker` nativo Android en modo reloj 24h) y botones de presets rápidos (15m, 25m, 45m, 1h, 2h, 4h).
- [x] Cálculo en tiempo real de hora de finalización proyectada ("Se liberará a las HH:MM").
- [x] Actualización de suite de tests unitarios (6/6 tests superados al 100%).
- [x] Recompilación incremental en 4s y despliegue del instalador actualizado.
- [x] Adaptación universal Android 8–15 (`<queries>` en `AndroidManifest.xml`, lista blanca multi-OEM Samsung/Xiaomi/OPPO/Honor/Google, botón de ajustes restringidos Android 13+, permisos `POST_NOTIFICATIONS` y protección contra crash en `BootReceiver`/`LockOverlayActivity`).
- [x] Configuración de firma `release` en `app/build.gradle` y flujo automático CI/CD `.github/workflows/release-apk.yml` para publicar `DumbLock.apk` en GitHub Releases.
- [ ] Subir el repositorio a GitHub y probar la descarga/instalación del APK desde GitHub Releases en Android.

## 🔜 ¿Qué es lo siguiente que debo hacer?
1. Crear el repositorio en GitHub (ej. `jvch0/DumbLock`) y hacer `git push -u origin main`.
2. Esperar ~90s a que GitHub Actions publique `DumbLock.apk` en **Releases**.
3. Descargar e instalar `DumbLock.apk` desde cualquier teléfono Android (habilitando *"Permitir ajustes restringidos"* en Android 13+ si el sistema bloquea Accesibilidad).
