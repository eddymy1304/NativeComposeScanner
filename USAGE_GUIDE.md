# Guía de Uso - Native Compose Scanner

Esta guía te ayudará a entender cómo usar y extender la aplicación de escaneo de códigos.

## 📱 Uso Básico de la Aplicación

### Primera Ejecución

1. **Instalación**: Ejecuta la aplicación en tu dispositivo Android
2. **Permiso de Cámara**: La app solicitará permiso de cámara automáticamente
3. **Conceder Permiso**: Presiona "Conceder Permiso" o "Permitir"
4. **Escanear**: Apunta la cámara a un código QR o código de barras

### Funciones Principales

#### 🔦 Activar/Desactivar Flash
- Presiona el botón **⚡** en la esquina superior derecha del visor de cámara
- El icono cambiará de color cuando el flash esté activo
- Útil para escanear en condiciones de poca luz

#### 🎯 Auto Focus
- Presiona el botón **🎯** en la esquina superior izquierda
- CameraX gestiona automáticamente el enfoque
- Puedes alternar esta función si necesitas control manual

#### 📋 Ver Resultado
- Cuando se detecta un código, aparecerá automáticamente en la parte inferior
- El dispositivo vibrará para confirmar la detección
- Verás el formato del código (QR_CODE, EAN_13, etc.)
- El contenido completo se mostrará en un campo de texto

#### ❌ Limpiar Resultado
- Presiona el botón **X** en la esquina superior derecha del card de resultados
- El resultado se limpiará y podrás escanear otro código

## 🛠️ Extender la Aplicación

### Agregar Nuevos Formatos de Código

Edita `CameraXBarcodeScanner.kt`:

```kotlin
private val barcodeScanner = BarcodeScanning.getClient(
    BarcodeScannerOptions.Builder()
        .setBarcodeFormats(
            Barcode.FORMAT_QR_CODE,
            Barcode.FORMAT_CODE_128,
            // Agrega más formatos aquí
            Barcode.FORMAT_ITF  // Ejemplo: agregar ITF
        )
        .build()
)
```

También actualiza el enum en `BarcodeResult.kt`:

```kotlin
enum class BarcodeFormat {
    QR_CODE,
    CODE_128,
    // ... otros formatos
    ITF,  // Agregar nuevo formato
    UNKNOWN
}
```

Y el mapper en `BarcodeMapper.kt`:

```kotlin
private fun mapBarcodeFormat(format: Int): BarcodeFormat {
    return when (format) {
        Barcode.FORMAT_QR_CODE -> BarcodeFormat.QR_CODE
        // ... otros formatos
        Barcode.FORMAT_ITF -> BarcodeFormat.ITF  // Agregar mapeo
        else -> BarcodeFormat.UNKNOWN
    }
}
```

### Agregar Acciones Personalizadas al Escanear

#### 1. Agregar un Nuevo Intent

Edita `ScannerContract.kt`:

```kotlin
sealed interface ScannerIntent {
    // ... intents existentes
    data class OnBarcodeScanned(val result: BarcodeResult) : ScannerIntent
    object CopyToClipboard : ScannerIntent  // Nuevo intent
}
```

#### 2. Manejar el Intent en el ViewModel

Edita `ScannerViewModel.kt`:

```kotlin
fun handleIntent(intent: ScannerIntent) {
    when (intent) {
        // ... casos existentes
        is ScannerIntent.CopyToClipboard -> copyToClipboard()
    }
}

private fun copyToClipboard() {
    val result = _state.value.scannedResult?.displayValue ?: return
    // Implementar lógica para copiar al portapapeles
    viewModelScope.launch {
        _effects.emit(ScannerEffect.ShowSuccess("Copiado al portapapeles"))
    }
}
```

#### 3. Agregar Botón en la UI

Edita `ScannerScreen.kt`:

```kotlin
@Composable
private fun ResultDisplaySection(
    scannedResult: BarcodeResult?,
    onClear: () -> Unit,
    onCopy: () -> Unit,  // Nuevo parámetro
    modifier: Modifier = Modifier
) {
    // ... código existente
    
    if (scannedResult != null) {
        // ... mostrar resultado
        
        Button(onClick = onCopy) {
            Icon(Icons.Default.ContentCopy, contentDescription = null)
            Text("Copiar")
        }
    }
}
```

### Agregar Historial de Escaneos

#### 1. Actualizar el Estado

```kotlin
data class ScannerState(
    val scannedResult: BarcodeResult? = null,
    val scanHistory: List<BarcodeResult> = emptyList(),  // Nuevo campo
    // ... otros campos
)
```

#### 2. Agregar Intent para Ver Historial

```kotlin
sealed interface ScannerIntent {
    // ... intents existentes
    object ShowHistory : ScannerIntent
    object ClearHistory : ScannerIntent
}
```

#### 3. Implementar en ViewModel

```kotlin
private fun onBarcodeScanned(result: BarcodeResult) {
    _state.update { 
        it.copy(
            scannedResult = result,
            scanHistory = it.scanHistory + result  // Agregar al historial
        )
    }
    viewModelScope.launch {
        _effects.emit(ScannerEffect.VibrateOnScan)
    }
}
```

### Agregar Sonido al Escanear

#### 1. Agregar Nuevo Effect

```kotlin
sealed interface ScannerEffect {
    data class ShowError(val message: String) : ScannerEffect
    object VibrateOnScan : ScannerEffect
    object PlayScanSound : ScannerEffect  // Nuevo effect
}
```

#### 2. Emitir el Effect

```kotlin
private fun onBarcodeScanned(result: BarcodeResult) {
    _state.update { it.copy(scannedResult = result) }
    viewModelScope.launch {
        _effects.emit(ScannerEffect.VibrateOnScan)
        _effects.emit(ScannerEffect.PlayScanSound)  // Emitir sonido
    }
}
```

#### 3. Manejar en la UI

```kotlin
LaunchedEffect(Unit) {
    viewModel.effects.collect { effect ->
        when (effect) {
            is ScannerEffect.VibrateOnScan -> vibrateDevice(context)
            is ScannerEffect.PlayScanSound -> playScanSound(context)  // Manejar
            is ScannerEffect.ShowError -> snackbarHostState.showSnackbar(effect.message)
        }
    }
}

private fun playScanSound(context: Context) {
    val mediaPlayer = MediaPlayer.create(context, R.raw.scan_sound)
    mediaPlayer.start()
    mediaPlayer.setOnCompletionListener { it.release() }
}
```

### Personalizar la Interfaz de Usuario

#### Cambiar Colores del Área de Escaneo

Edita la función `ScannerCornerIndicators()` en `ScannerScreen.kt`:

```kotlin
@Composable
private fun ScannerCornerIndicators() {
    val cornerSize = 50.dp  // Cambiar tamaño
    val cornerThickness = 6.dp  // Cambiar grosor
    val cornerColor = Color(0xFF00FF00)  // Verde brillante
    
    // ... resto del código
}
```

#### Cambiar Tamaño del Área de Escaneo

```kotlin
// Scan area indicator (center)
Box(
    modifier = Modifier
        .align(Alignment.Center)
        .size(300.dp)  // Cambiar de 250.dp a 300.dp
        .background(Color.Transparent)
        .clip(RoundedCornerShape(16.dp))
) {
    ScannerCornerIndicators()
}
```

## 🔧 Configuración Avanzada

### Ajustar la Velocidad de Escaneo

En `CameraXBarcodeScanner.kt`:

```kotlin
val imageAnalysis = ImageAnalysis.Builder()
    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
    .setTargetResolution(Size(1280, 720))  // Ajustar resolución
    .build()
```

### Cambiar la Cámara (Frontal/Trasera)

```kotlin
// Cámara frontal
val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

// Cámara trasera (por defecto)
val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
```

### Agregar Zoom

```kotlin
fun setZoomLevel(zoomRatio: Float) {
    camera?.cameraControl?.setZoomRatio(zoomRatio)
}
```

Luego en el ViewModel:

```kotlin
sealed interface ScannerIntent {
    // ... intents existentes
    data class SetZoom(val level: Float) : ScannerIntent
}

private fun setZoom(level: Float) {
    cameraScanner.setZoomLevel(level)
}
```

## 🧪 Testing

### Ejecutar Tests Unitarios

```bash
gradlew.bat test
```

### Ejecutar Tests de UI

```bash
gradlew.bat connectedAndroidTest
```

### Crear un Test Personalizado

```kotlin
@Test
fun `handleIntent with specific barcode format should update state correctly`() = runTest {
    // Given
    val eanBarcode = BarcodeResult(
        rawValue = "1234567890123",
        format = BarcodeFormat.EAN_13
    )
    
    // When
    viewModel.handleIntent(ScannerIntent.OnBarcodeScanned(eanBarcode))
    advanceUntilIdle()
    
    // Then
    val state = viewModel.state.value
    assertEquals(BarcodeFormat.EAN_13, state.scannedResult?.format)
    assertEquals("1234567890123", state.scannedResult?.rawValue)
}
```

## 📊 Mejores Prácticas

### 1. **Manejo de Recursos**
Siempre cierra los recursos de la cámara cuando la app pasa a segundo plano:

```kotlin
override fun onCleared() {
    super.onCleared()
    cameraScanner.shutdown()
}
```

### 2. **Manejo de Permisos**
Siempre verifica los permisos antes de acceder a la cámara:

```kotlin
if (cameraPermissionState.status.isGranted) {
    // Iniciar cámara
} else {
    // Mostrar UI de permiso denegado
}
```

### 3. **Estado Inmutable**
Siempre usa `copy()` para actualizar el estado:

```kotlin
_state.update { it.copy(isFlashEnabled = true) }
// Nunca: _state.value.isFlashEnabled = true
```

### 4. **Efectos Secundarios**
Usa Effects para acciones que no modifican el estado directamente:

```kotlin
viewModelScope.launch {
    _effects.emit(ScannerEffect.VibrateOnScan)
}
```

## 🐛 Solución de Problemas Comunes

### La Cámara No Se Inicia
- Verifica que el permiso de cámara esté concedido
- Asegúrate de que el dispositivo tenga una cámara funcional
- Revisa los logs de Android Studio para ver errores específicos

### El Escaneo Es Muy Lento
- Reduce la resolución de la imagen en `ImageAnalysis`
- Limita los formatos de código a solo los que necesitas
- Verifica que el dispositivo tenga suficiente memoria

### El Flash No Funciona
- No todos los dispositivos tienen flash
- Verifica que `camera.cameraInfo.hasFlashUnit()` retorne `true`

### Los Códigos No Se Detectan
- Asegúrate de que el código esté dentro del área de escaneo
- Verifica que el formato del código esté incluido en `setBarcodeFormats()`
- Mejora la iluminación o activa el flash

## 📚 Recursos Adicionales

- [Documentación de CameraX](https://developer.android.com/training/camerax)
- [Documentación de MLKit Barcode Scanning](https://developers.google.com/ml-kit/vision/barcode-scanning)
- [Guía de Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Patrón MVI](https://developer.android.com/topic/architecture)

---

¿Necesitas ayuda? Revisa el código fuente y los comentarios en cada archivo para más detalles.

