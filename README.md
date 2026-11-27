# KALLEY NEXUS — Launcher para Android TV

Proyecto Android nativo en Java, diseñado para televisores y navegación con control remoto. Interfaz oscura, acentos azul eléctrico/cian, reloj y detección de aplicaciones instaladas.

## Compatibilidad objetivo
- Televisor Kalley con Android TV 14.
- ABI objetivo: `armeabi-v7a` (coincide con el userspace reportado por el televisor).
- `minSdk 23`, `targetSdk 28` para mantener compatibilidad con el firmware.
- No requiere root ni modifica el firmware.

## Compilar el APK con GitHub Actions
Este paquete contiene el código fuente y el flujo de compilación. El entorno donde se preparó no tiene Android SDK ni Gradle instalados, así que aquí no se ha generado ni verificado un APK.

1. Crea un repositorio nuevo en GitHub.
2. Descomprime este proyecto y sube el contenido de `kalley_nexus/` a la raíz del repositorio (incluida la carpeta `.github`).
3. En GitHub abre **Actions** y ejecuta **Build KALLEY NEXUS APK**; también se ejecuta al subir cambios a `main`.
4. Cuando termine correctamente, abre la ejecución y descarga el artefacto **KALLEY-NEXUS-APK**.
5. Extrae `app-debug.apk` y pásalo al televisor o instálalo por ADB.

## Instalación por ADB desde Termux
Con el televisor conectado y autorizado por ADB:

```bash
adb install -r app-debug.apk
```

Para abrirlo:

```bash
adb shell monkey -p com.kalley.nexus 1
```

Para probar la selección como pantalla de inicio, pulsa el botón Inicio del control remoto y elige KALLEY NEXUS si el firmware ofrece el selector. Algunos firmwares pueden restringir launchers de terceros.

## Seguridad y reversión
- No desinstala ni deshabilita Google TV Launcher.
- No solicita permisos de ubicación, micrófono, cámara ni VPN.
- Para volver al launcher original, usa Ajustes > Aplicaciones > Aplicaciones predeterminadas / Aplicación de inicio (el nombre puede variar según el firmware).
- La primera versión es una base funcional: no incluye streaming propio, clima en vivo ni integración privilegiada con funciones internas de Kalley.
