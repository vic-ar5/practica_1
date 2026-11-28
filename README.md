# Práctica 1 · Unidad 3 — Registro de Incidencias

Proyecto Android **nativo en Kotlin** para la práctica de *Pruebas y Liberación del desarrollo móvil* (UT Costa, DITI).

Incluye las tres actividades del documento:

1. **Pruebas unitarias + compatibilidad** → 6 pruebas JUnit de la lógica de negocio y UI responsive en un solo layout adaptable (teléfono compacto y pantalla grande).
2. **Permisos Just-in-Time** → Cámara y GPS se solicitan solo al pulsar su botón; galería con **Photo Picker** nativo (sin `READ_EXTERNAL_STORAGE`); rechazo manejado sin crash y con acceso a Ajustes.
3. **Debug vs Release** → APK Debug y APK Release **firmado** con Keystore propio y optimizado con **R8** (shrink + ofuscación).

---

## Datos ya medidos en este equipo

| Indicador técnico | Debug | Release |
|---|---|---|
| Tamaño final del APK | **7.31 MB** | **1.66 MB** |
| Firma | Keystore de depuración (temporal) | Keystore oficial `release.jks` |
| Ofuscación / R8 | No | Sí (R8 9.2.14, mapping generado) |
| Logs | Visibles en Logcat | Sin logs de depuración |

- Pruebas unitarias: **6 ejecutadas, 0 fallos** (`CalculadoraIncidenciasTest`).
- DN del certificado Release: `CN=Universidad Tecnologica de la Costa, OU=DITI, O=UT Costa, L=San Blas, ST=Nayarit, C=MX`.

> Credenciales del Keystore (solo para la práctica): contraseña `utcosta123`, alias `practica1`.
> En un proyecto real **no** se suben el `.jks` ni `keystore.properties` al repositorio (ya están en `.gitignore`).

---

## Requisitos

- Android Studio instalado (AGP 9.2.1, Gradle 9.4.1, JDK 17+).
- SDK Android 37 y Build-Tools 36+ (ya presentes en este equipo).
- Para el Release: un teléfono Android físico con depuración USB activada.

---

## Abrir el proyecto

1. Android Studio → **Open** → carpeta:
   `C:\Users\victo\AndroidStudioProjects\Practica1Unidad3`
2. Espera el *Gradle Sync*.
3. Ejecuta con **Run ▶** en un emulador o teléfono.

---

## Actividad 1 — Pruebas

### 1.1 Ejecutar las pruebas unitarias

Desde Android Studio: clic derecho en `app/src/test/java/.../CalculadoraIncidenciasTest.kt` → **Run**.

O por consola, en la raíz del proyecto:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Reporte HTML: `app\build\reports\tests\testDebugUnitTest\index.html`
Resultado XML: `app\build\test-results\testDebugUnitTest\`

**Captura sugerida:** la ventana *Run* de Android Studio con los 6 tests en verde (nombre del archivo `01_pruebas_unitarias.png`).

### 1.2 Compatibilidad de pantallas

El layout usa `NestedScrollView` + `adjustResize`, sin alturas fijas, para adaptarse a cualquier tamaño.

1. Crea/usa un **teléfono compacto (~5")** y una **tablet o pantalla grande** (AVD *Resizable* o un dispositivo físico).
2. Abre la app en cada uno y verifica que ningún botón/campo quede cortado ni tapado por el teclado.
3. Captura ambas pantallas (`02_compatibilidad_telefono.png` y `03_compatibilidad_tablet.png`).
4. Prueba abrir el teclado en los campos y confirma que el contenido se desplaza.

---

## Actividad 2 — Permisos

| Acción | Comportamiento esperado |
|---|---|
| Abrir la app | No pide ningún permiso. |
| **Tomar foto** | Pide Cámara en ese momento (Just-in-Time). Si aceptas, abre la cámara. |
| **Elegir de galería** | Abre el **Photo Picker** nativo; no pide permiso de almacenamiento. |
| **Obtener ubicación** | Pide Ubicación en ese momento; muestra latitud/longitud. |
| Elegir **"No permitir"** | No hay crash: se deshabilita solo esa función y aparece un diálogo con **Ir a ajustes**. |
| Volver desde Ajustes tras conceder | El botón se rehabilita automáticamente (`onResume`). |

**Capturas sugeridas:** `04_permiso_concedido.png` (diálogo del sistema o GPS funcionando) y `05_permiso_rechazado.png` (diálogo "Permiso no concedido" con botón *Ir a ajustes*).

---

## Actividad 3 — Debug vs Release

### 3.1 Compilar ambos paquetes

```powershell
.\gradlew.bat :app:assembleDebug :app:assembleRelease
```

Ubicaciones:

- Debug: `app\build\outputs\apk\debug\app-debug.apk`
- Release: `app\build\outputs\apk\release\app-release.apk`

El Release ya está firmado y optimizado con R8 (`isMinifyEnabled = true`, `isShrinkResources = true`).
Evidencia de ofuscación: `app\build\outputs\mapping\release\mapping.txt`.

### 3.2 Instalar el Release en el teléfono físico

1. Activa **Opciones de desarrollador → Depuración USB** en el teléfono y conéctalo.
2. Verifica que aparezca:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices
```

3. Instala (desinstala antes la versión debug si estaba instalada):

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r "app\build\outputs\apk\release\app-release.apk"
```

4. Abre la app y prueba: cálculo, cámara, Photo Picker y GPS. Captura la app en el teléfono (`06_release_instalado.png`).

### 3.3 Recrear el Keystore (opcional)

```powershell
keytool -genkeypair -v -keystore app\release.jks -alias practica1 ^
  -keyalg RSA -keysize 2048 -validity 10000 -storetype PKCS12 ^
  -storepass utcosta123 -keypass utcosta123 ^
  -dname "CN=Universidad Tecnologica de la Costa, OU=DITI, O=UT Costa, L=San Blas, ST=Nayarit, C=MX"
```

---

## Reporte PDF

Abre `reporte\Reporte.html` en el navegador. Las capturas se cargan automáticamente si las guardas en `reporte\evidencias\` con estos nombres:

```
01_pruebas_unitarias.png
02_compatibilidad_telefono.png
03_compatibilidad_tablet.png
04_permiso_concedido.png
05_permiso_rechazado.png
06_release_instalado.png
```

Luego: **Ctrl + P → Guardar como PDF → Tamaño A4 → Márgenes predeterminados**. El HTML ya trae portada, datos medidos y la tabla comparativa.

---

## Estructura del proyecto

```
app/src/main/java/com/utcosta/practica1/
├── MainActivity.kt                     # UI + permisos Just-in-Time + cámara/GPS/Photo Picker
└── domain/CalculadoraIncidencias.kt    # Lógica de negocio (subtotal, IVA, validaciones)

app/src/test/java/com/utcosta/practica1/
└── CalculadoraIncidenciasTest.kt       # 6 pruebas unitarias JUnit

app/src/main/res/layout/activity_main.xml  # Layout responsive
app/src/main/AndroidManifest.xml           # Permisos Cámara/GPS (sin READ_EXTERNAL_STORAGE)
app/proguard-rules.pro                     # Reglas R8
keystore.properties                        # Credenciales del Keystore (no subir)
app/release.jks                            # Keystore de firma (no subir)
```
