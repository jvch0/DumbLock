#!/usr/bin/env bash
# Script de instalación y configuración exprés para Honor Magic 5 Lite vía ADB
set -e

APK_PATH="$(dirname "$0")/DumbLock_Honor.apk"
PACKAGE_NAME="com.dumblock.detox"
SERVICE_NAME="${PACKAGE_NAME}/${PACKAGE_NAME}.service.AppBlockerAccessibilityService"

echo "📱 Comprobando conexión del Honor Magic 5 Lite..."
DEVICE_COUNT=$(adb devices | grep -v "List" | grep "device$" | wc -l)

if [ "$DEVICE_COUNT" -eq 0 ]; then
    echo "❌ No se detectó ningún teléfono conectado con Depuración USB activa."
    echo "👉 Asegúrate de:"
    echo "   1. Conectar el Honor Magic 5 Lite por cable USB a la laptop."
    echo "   2. En el teléfono: Ajustes -> Acerca del teléfono -> Tocar 7 veces 'Número de compilación'."
    echo "   3. Ir a Sistema y actualizaciones -> Opciones de desarrollador -> Activar 'Depuración USB'."
    echo "   4. En la pantalla del celular, presionar 'Permitir siempre la depuración USB desde este equipo'."
    exit 1
fi

echo "✅ Teléfono detectado. Instalando APK ($APK_PATH)..."
adb install -r "$APK_PATH"

echo "⚡ Configurando permisos del sistema automáticamente vía ADB..."
# Conceder superposición en pantalla (Overlay)
adb shell appops set "$PACKAGE_NAME" SYSTEM_ALERT_WINDOW allow

# Conceder permiso de llamada directa SOS
adb shell pm grant "$PACKAGE_NAME" android.permission.CALL_PHONE || true

# Ignorar optimizaciones de batería en modo reposo (Doze)
adb shell dumpsys deviceidle whitelist +"$PACKAGE_NAME" || true

# Activar el Centinela de Accesibilidad automáticamente
echo "🛡️ Activando servicio de Accesibilidad DumbLock..."
CURRENT_SERVICES=$(adb shell settings get secure enabled_accessibility_services || echo "")
if [[ "$CURRENT_SERVICES" != *"$SERVICE_NAME"* ]]; then
    if [ -z "$CURRENT_SERVICES" ] || [ "$CURRENT_SERVICES" == "null" ]; then
        NEW_SERVICES="$SERVICE_NAME"
    else
        NEW_SERVICES="${CURRENT_SERVICES}:${SERVICE_NAME}"
    fi
    adb shell settings put secure enabled_accessibility_services "$NEW_SERVICES"
fi
adb shell settings put secure accessibility_enabled 1

echo ""
echo "🎉 ¡Instalación y configuración completadas con éxito!"
echo "🚀 Abriendo DumbLock en tu Honor Magic 5 Lite..."
adb shell monkey -p "$PACKAGE_NAME" -c android.intent.category.LAUNCHER 1 > /dev/null 2>&1

echo "✨ Listo. ¡Ya puedes elegir el tiempo de concentración y comenzar!"
