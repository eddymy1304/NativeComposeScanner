# Native Compose Scanner

Aplicación Android de escaneo de códigos QR y códigos de barras implementada con **CameraX**, **MLKit** y **Jetpack Compose**, siguiendo la arquitectura **MVI** (Model-View-Intent) y principios de **Clean Code**.

## 🏗️ Arquitectura

La aplicación sigue una arquitectura MVI limpia con las siguientes capas:

### Domain Layer (Capa de Dominio)
- **`BarcodeResult.kt`**: Modelo de dominio que representa el resultado de un escaneo
- **`BarcodeFormat.kt`**: Enum con los formatos de códigos soportados
- **`BarcodeScannerRepository.kt`**: Interfaz del repositorio (Clean Architecture)

### Data Layer (Capa de Datos)
- **`CameraXBarcodeScanner.kt`**: Implementación de CameraX para escaneo de códigos
- **`BarcodeMapper.kt`**: Mapper para convertir modelos de MLKit a modelos de dominio

### Presentation Layer (Capa de Presentación)
- **`ScannerContract.kt`**: Contrato MVI (State, Intent, Effect)
- **`ScannerViewModel.kt`**: ViewModel que gestiona el estado y los intents
- **`ScannerScreen.kt`**: Composable principal de la pantalla
- **`CameraPreview.kt`**: Composable que envuelve la vista de CameraX

## ✨ Características

### Funcionalidades Implementadas

1. **Escaneo de Códigos QR y Códigos de Barras**
   - Soporte para múltiples formatos: QR Code, Code 128, Code 39, EAN-13, UPC-A, etc.
   - Detección automática en tiempo real
   - Vibración al detectar un código

2. **Vista de Cámara**
   - Preview en tiempo real
   - Indicadores visuales de área de escaneo
   - Diseño con esquinas destacadas para guiar al usuario

3. **Controles de Cámara**
   - **Flash**: Botón flotante en la esquina superior derecha para activar/desactivar el flash
   - **Auto Focus**: Botón flotante en la esquina superior izquierda (CameraX maneja el enfoque automáticamente)

4. **Resultado del Escaneo**
   - Card en la parte inferior mostrando el resultado
   - TextField de solo lectura con el contenido escaneado
   - Muestra el formato del código (QR, EAN-13, etc.)
   - Botón para limpiar el resultado

5. **Gestión de Permisos**
   - Solicitud de permiso de cámara usando Accompanist Permissions
   - UI amigable cuando el permiso no está concedido

## 🛠️ Tecnologías Utilizadas

- **Kotlin**: Lenguaje principal
- **Jetpack Compose**: UI moderna y declarativa
- **CameraX**: API de cámara de Android Jetpack
- **MLKit Barcode Scanning**: Detección de códigos de Google
- **Accompanist Permissions**: Gestión de permisos en Compose
- **Coroutines & Flow**: Programación asíncrona
- **Material 3**: Sistema de diseño de Material Design

## 📦 Dependencias

```kotlin
// CameraX
implementation("androidx.camera:camera-camera2:1.3.1")
implementation("androidx.camera:camera-lifecycle:1.3.1")
implementation("androidx.camera:camera-view:1.3.1")

// MLKit
implementation("com.google.mlkit:barcode-scanning:17.3.0")

// Accompanist Permissions
implementation("com.google.accompanist:accompanist-permissions:0.34.0")
```

## 🚀 Cómo Usar

1. **Sincronizar dependencias**: El proyecto usa Gradle Version Catalogs, asegúrate de sincronizar
2. **Ejecutar la aplicación**: La app solicitará permiso de cámara al iniciar
3. **Escanear códigos**: Apunta la cámara al código QR o código de barras
4. **Ver resultado**: El resultado aparecerá automáticamente en la parte inferior

## 🎨 Arquitectura MVI

### State (Estado)
```kotlin
data class ScannerState(
    val scannedResult: BarcodeResult? = null,
    val isFlashEnabled: Boolean = false,
    val isAutoFocusEnabled: Boolean = true,
    val isCameraPermissionGranted: Boolean = false,
    val errorMessage: String? = null
)
```

### Intent (Intención del Usuario)
```kotlin
sealed interface ScannerIntent {
    data class OnBarcodeScanned(val result: BarcodeResult) : ScannerIntent
    object ToggleFlash : ScannerIntent
    object ToggleAutoFocus : ScannerIntent
    object ClearResult : ScannerIntent
    data class OnPermissionResult(val granted: Boolean) : ScannerIntent
}
```

### Effect (Efectos Secundarios)
```kotlin
sealed interface ScannerEffect {
    data class ShowError(val message: String) : ScannerEffect
    object VibrateOnScan : ScannerEffect
}
```

## 📱 UI Components

- **CameraPreview**: Vista de la cámara usando AndroidView
- **CameraControlsOverlay**: Botones flotantes para flash y auto focus
- **ScannerCornerIndicators**: Indicadores visuales del área de escaneo
- **ResultDisplaySection**: Card con el resultado del escaneo
- **PermissionDeniedContent**: UI cuando no hay permiso de cámara

## 🔒 Permisos Requeridos

- `android.permission.CAMERA`: Para acceder a la cámara
- `android.permission.VIBRATE`: Para vibración al escanear

## 🎯 Buenas Prácticas Implementadas

1. **Separación de capas**: Domain, Data, Presentation
2. **Single Responsibility**: Cada clase tiene una única responsabilidad
3. **Dependency Inversion**: Uso de interfaces en la capa de dominio
4. **Immutability**: Estados inmutables en MVI
5. **Composición**: Componentes pequeños y reutilizables
6. **Resource Management**: Cierre apropiado de recursos de cámara
7. **Error Handling**: Manejo de permisos y errores de cámara

## 📋 Requisitos

- Android SDK 27 (Android 8.1) o superior
- Target SDK 36
- Dispositivo con cámara

## 🔄 Flujo de Datos

```
User Action → Intent → ViewModel → State Update → UI Re-composition
                ↓
           Side Effects (Vibration, Snackbar)
```

---

**Autor**: Implementación siguiendo Clean Architecture y MVI
**Versión**: 1.0

