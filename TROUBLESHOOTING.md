# 🔧 Solución de Problemas - Cámara No Se Muestra

## ✅ Cambios Realizados

### 1. Refactorización de CameraXBarcodeScanner
**Problema:** El método `startScanning()` retornaba un Flow que no se estaba colectando.

**Solución:** Simplificamos el método para que configure la cámara directamente sin Flow.

```kotlin
// ❌ Antes (Flow sin colectar):
fun startScanning(...): Flow<BarcodeResult> = callbackFlow { ... }

// ✅ Ahora (configuración directa):
fun startScanning(...) { 
    // Configura cámara directamente
}
```

### 2. Actualización de CameraPreview
**Cambio:** Movimos la inicialización de la cámara al `factory` del AndroidView en lugar del `update`.

```kotlin
AndroidView(
    factory = { context ->
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }.also { previewView ->
            // Inicialización aquí
            cameraScanner.startScanning(...)
        }
    }
)
```

### 3. Corrección de compileSdk
**Problema:** Sintaxis incorrecta `compileSdk { version = release(36) }`

**Solución:** Cambiado a `compileSdk = 34`

---

## 📋 Lista de Verificación

### Antes de Ejecutar la App

- [x] ✅ Código corregido
- [x] ✅ compileSdk y targetSdk ajustados a 34
- [ ] ⏳ Sincronizar Gradle (File → Sync Project with Gradle Files)
- [ ] ⏳ Clean Project (Build → Clean Project)
- [ ] ⏳ Rebuild Project (Build → Rebuild Project)

### Al Ejecutar la App

1. **Verificar Permisos**
   - La app debe solicitar permiso de cámara
   - Asegúrate de conceder el permiso

2. **Verificar Logs**
   - Abre Logcat en Android Studio
   - Filtra por "CameraX" y "MLKit"
   - Busca errores en rojo

3. **Verificar Dispositivo**
   - Usa un dispositivo físico (no emulador)
   - La cámara del dispositivo debe funcionar correctamente
   - Cierra otras apps que usen la cámara

---

## 🐛 Problemas Comunes y Soluciones

### Problema 1: Pantalla Negra
**Causa:** Permiso de cámara no concedido o negado

**Solución:**
1. Ve a Configuración → Apps → NativeComposeScanner → Permisos
2. Asegura que el permiso de Cámara esté activado
3. Desinstala y reinstala la app

### Problema 2: App Cierra al Abrir
**Causa:** Excepción en CameraX

**Solución:**
1. Verifica Logcat para ver el error exacto
2. Asegúrate de que el dispositivo tenga Android 8.1+ (API 27+)
3. Prueba en otro dispositivo

### Problema 3: Cámara Se Ve Pero No Escanea
**Causa:** MLKit no está detectando códigos

**Solución:**
1. Asegúrate de tener buena iluminación
2. Mantén el código QR/barras estable frente a la cámara
3. Verifica que el código esté dentro del área marcada

### Problema 4: "Unresolved reference: viewModel"
**Causa:** Gradle no sincronizado

**Solución:**
1. File → Sync Project with Gradle Files
2. Build → Clean Project
3. Build → Rebuild Project

---

## 🧪 Pruebas Paso a Paso

### Paso 1: Verificar Compilación
```bash
gradlew.bat assembleDebug
```
Debe completarse sin errores.

### Paso 2: Instalar en Dispositivo
```bash
gradlew.bat installDebug
```
O usa el botón Run en Android Studio.

### Paso 3: Verificar Inicio
1. La app abre
2. Aparece el TopAppBar "Escáner QR/Código de Barras"
3. Solicita permiso de cámara
4. Después de conceder permiso, la cámara debe mostrarse

### Paso 4: Verificar Vista de Cámara
- Debes ver la imagen de la cámara en tiempo real
- Los botones de Flash (⭐) y Auto Focus (⚙️) deben estar visibles
- El área de escaneo con esquinas debe estar visible

### Paso 5: Probar Escaneo
1. Abre un código QR en tu computadora o imprime uno
2. Apunta la cámara al código
3. El dispositivo debe vibrar
4. El resultado debe aparecer en la parte inferior

---

## 📱 Comandos Útiles para Debugging

### Ver Logs de CameraX
```bash
adb logcat | findstr "CameraX"
```

### Ver Logs de MLKit
```bash
adb logcat | findstr "MLKit"
```

### Ver Logs de la App
```bash
adb logcat | findstr "nativecomposescanner"
```

### Limpiar e Instalar
```bash
gradlew.bat clean
gradlew.bat installDebug
```

### Ver Permisos de la App
```bash
adb shell dumpsys package com.example.nativecomposescanner | findstr "permission"
```

---

## 🔍 Cómo Verificar Si La Cámara Está Inicializando

Agrega logs temporales para debugging:

### En CameraXBarcodeScanner.kt:
```kotlin
fun startScanning(...) {
    android.util.Log.d("ScannerDebug", "startScanning called")
    
    try {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(previewView.context)
        android.util.Log.d("ScannerDebug", "Camera provider future created")
        
        cameraProviderFuture.addListener({
            android.util.Log.d("ScannerDebug", "Camera provider listener triggered")
            try {
                val provider = cameraProviderFuture.get()
                android.util.Log.d("ScannerDebug", "Camera provider obtained")
                // ... resto del código
            } catch (e: Exception) {
                android.util.Log.e("ScannerDebug", "Error binding camera", e)
            }
        }, ...)
    } catch (e: Exception) {
        android.util.Log.e("ScannerDebug", "Error getting camera provider", e)
    }
}
```

Luego verifica en Logcat:
```bash
adb logcat | findstr "ScannerDebug"
```

---

## ✅ Checklist Final

Antes de reportar que no funciona, verifica:

- [ ] Gradle sincronizado sin errores
- [ ] Proyecto compilado sin errores (Build → Rebuild Project)
- [ ] Dispositivo físico usado (no emulador)
- [ ] Permiso de cámara concedido
- [ ] Android 8.1+ (API 27+)
- [ ] Cámara del dispositivo funciona en otras apps
- [ ] Buena iluminación para escanear
- [ ] Logcat revisado para errores

---

## 🆘 Si Aún No Funciona

Si después de todo esto la cámara sigue sin mostrarse:

1. **Captura Logcat completo:**
   ```bash
   adb logcat > logcat.txt
   ```
   Y revisa `logcat.txt` buscando errores.

2. **Verifica info del dispositivo:**
   ```bash
   adb shell getprop ro.build.version.sdk
   ```
   Debe ser >= 27

3. **Reinstala completamente:**
   ```bash
   adb uninstall com.example.nativecomposescanner
   gradlew.bat installDebug
   ```

---

## 💡 Códigos QR de Prueba

Para probar rápidamente, puedes generar códigos QR online:
- https://www.qr-code-generator.com/
- https://www.the-qrcode-generator.com/

O escanea este ejemplo simple: Crea un QR con el texto "Hello Scanner!"

---

**Con estos cambios, la cámara debería mostrarse correctamente.** Si sigue sin funcionar, revisa los logs en Logcat para identificar el error específico.

