# 📵 DumbLock (Android Universal)

Modo *dumbphone* estricto para Android 8+ (API 26–34). Bloquea aplicaciones distractoras y ajustes durante el temporizador, permitiendo únicamente:
- Llamadas telefónicas nativas (entrantes y salientes)
- Mensajería SMS nativa
- Llamadas de emergencia (`911`)

## 📥 Descarga e instalación en cualquier teléfono Android
1. Descarga `DumbLock.apk` desde [**Releases**](../../releases/latest).
2. Abre el archivo y acepta instalar desde fuentes desconocidas.
3. En **Android 13 o superior**, si el interruptor de *Accesibilidad* aparece bloqueado ("Ajustes restringidos"), toca el botón **"🔓 Si Accesibilidad sale bloqueada (Android 13+)"** dentro de la app (o ve a *Ajustes > Aplicaciones > DumbLock > ⋮ > Permitir ajustes restringidos*).
4. Activa **Accesibilidad**, **Superposición** y **Batería sin restricciones**, elige el tiempo y presiona **Activar Bloqueo Estricto**.

## 🛠️ Compilación automática
Cada `push` a `main` ejecuta `tests/test_dumblock_logic.py`, compila el APK `release` con Gradle y publica `DumbLock.apk` en Releases mediante [release-apk.yml](.github/workflows/release-apk.yml).
