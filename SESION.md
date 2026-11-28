# Sesión de trabajo — Práctica 1 Unidad 3

**Fecha:** 27 de noviembre de 2026
**Proyecto:** `C:\Users\victo\AndroidStudioProjects\Practica1Unidad3`
**App:** Registro de Incidencias (Kotlin nativo · Android)
**Paquete:** `com.utcosta.practica1`

---

## Estado: COMPLETADO (solo faltan capturas y PDF)

### Lo que ya está hecho y verificado

| Elemento | Estado |
|---|---|
| Proyecto Android completo (AGP 9.2.1 / Gradle 9.4.1 / compileSdk 37 / minSdk 24) | ✅ |
| Lógica de negocio `domain/CalculadoraIncidencias.kt` | ✅ |
| 6 pruebas unitarias JUnit (`CalculadoraIncidenciasTest`) | ✅ 6/6, 0 fallos |
| Layout responsive (`NestedScrollView` + `adjustResize`) | ✅ |
| Permisos Just-in-Time Cámara y GPS | ✅ |
| Photo Picker nativo (sin `READ_EXTERNAL_STORAGE`) | ✅ |
| Manejo de rechazo sin crash + "Ir a ajustes" | ✅ |
| Keystore oficial `app/release.jks` (pass `utcosta123`, alias `practica1`) | ✅ |
| APK Debug | ✅ 7.31 MB |
| APK Release firmado + R8 | ✅ 1.66 MB |
| Lint | ✅ 0 errores (8 warnings) |
| Release instalado y abierto en OPPO CPH2689 | ✅ |

### Datos técnicos medidos

- **Debug:** `app\build\outputs\apk\debug\app-debug.apk` → 7.31 MB
- **Release:** `app\build\outputs\apk\release\app-release.apk` → 1.66 MB
- **R8:** versión 9.2.14; mapping en `app\build\outputs\mapping\release\mapping.txt`
- **DN del certificado:** `CN=Universidad Tecnologica de la Costa, OU=DITI, O=UT Costa, L=San Blas, ST=Nayarit, C=MX`
- **SHA-256:** `5dc3987b9f6ea8ced54138fa7782ad1c4cbcc6e587dc935f65261239cb82ad6d`
- **Pruebas:** `tests=6 failures=0 errors=0` (0.042 s)

### Rutas clave

```
Proyecto:      C:\Users\victo\AndroidStudioProjects\Practica1Unidad3
Test:          app\src\test\java\com\utcosta\practica1\CalculadoraIncidenciasTest.kt
Reporte tests: app\build\reports\tests\testDebugUnitTest\index.html
APK Debug:     app\build\outputs\apk\debug\app-debug.apk
APK Release:   app\build\outputs\apk\release\app-release.apk
Keystore:      app\release.jks  +  keystore.properties
Reporte HTML:  reporte\Reporte.html
Evidencias:    reporte\evidencias\
README:        README.md
```

### Evidencia ya guardada

- `reporte\evidencias\06_release_instalado.png` (Release corriendo en el OPPO CPH2689)

### Pendiente (hacer en Android Studio / teléfono)

1. Capturar y guardar en `reporte\evidencias\`:
   - `01_pruebas_unitarias.png` → Run de los 6 tests en verde
   - `02_compatibilidad_telefono.png` → pantalla compacta
   - `03_compatibilidad_tablet.png` → pantalla grande
   - `04_permiso_concedido.png` → cámara o GPS funcionando
   - `05_permiso_rechazado.png` → diálogo "Permiso no concedido" con "Ir a ajustes"
2. Abrir `reporte\Reporte.html` y **Ctrl+P → Guardar como PDF (A4)**.
3. Subir: repositorio + `app-release.apk` + reporte PDF.

### Comandos útiles

```powershell
# Pruebas unitarias
.\gradlew.bat :app:testDebugUnitTest

# Compilar Debug y Release
.\gradlew.bat :app:assembleDebug :app:assembleRelease

# Instalar Release en el teléfono
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r "app\build\outputs\apk\release\app-release.apk"
```

### Notas importantes

- El ▶ de Android Studio instala la variante **Debug**; el APK **Release** se instala aparte con `adb install`.
- Debug y Release tienen firmas distintas: para cambiar de una a otra puede pedir desinstalar la anterior.
- No subir `app/release.jks` ni `keystore.properties` a un repositorio público (están en `.gitignore`).
- Credenciales del Keystore solo para la práctica: `utcosta123` / alias `practica1`.
