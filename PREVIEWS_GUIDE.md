# Guía de Previews de Composables

Este documento describe todos los previews disponibles en el proyecto NativeComposeScanner.

## Descripción General

Los previews de Jetpack Compose permiten visualizar los componentes de la interfaz de usuario sin necesidad de ejecutar la aplicación completa. Esto acelera el desarrollo y facilita la detección de problemas visuales.

**Total de Previews: 18** (11 componentes individuales + 7 pantalla completa)

## Previews Disponibles

### ScannerScreen.kt

Este archivo contiene todos los previews de los componentes de la pantalla del escáner:

#### 1. Camera Controls Overlay (Controles de Cámara)

**Preview: `PreviewCameraControlsOverlayFlashOff`**
- Nombre: "Camera Controls - Flash Off"
- Descripción: Muestra los controles de la cámara con el flash desactivado
- Estado: Flash OFF, Auto Focus ON

**Preview: `PreviewCameraControlsOverlayFlashOn`**
- Nombre: "Camera Controls - Flash On"
- Descripción: Muestra los controles de la cámara con el flash activado
- Estado: Flash ON, Auto Focus ON

**Preview: `PreviewCameraControlsOverlayAutoFocusOff`**
- Nombre: "Camera Controls - Auto Focus Off"
- Descripción: Muestra los controles de la cámara con el enfoque automático desactivado
- Estado: Flash OFF, Auto Focus OFF

#### 2. Scanner Corner Indicators (Indicadores de Esquina)

**Preview: `PreviewScannerCornerIndicators`**
- Nombre: "Scanner Corner Indicators"
- Descripción: Muestra los indicadores de las esquinas del área de escaneo
- Tamaño: 250.dp x 250.dp

#### 3. Result Display Section (Sección de Resultados)

**Preview: `PreviewResultDisplaySectionEmpty`**
- Nombre: "Result Display - Empty"
- Descripción: Muestra la sección de resultados cuando no hay código escaneado
- Estado: Sin resultado

**Preview: `PreviewResultDisplaySectionQRCode`**
- Nombre: "Result Display - QR Code"
- Descripción: Muestra la sección de resultados con un código QR escaneado
- Datos de ejemplo: URL "https://www.example.com"
- Formato: QR_CODE

**Preview: `PreviewResultDisplaySectionBarcode`**
- Nombre: "Result Display - Barcode"
- Descripción: Muestra la sección de resultados con un código de barras escaneado
- Datos de ejemplo: "1234567890123"
- Formato: EAN_13

**Preview: `PreviewResultDisplaySectionLongText`**
- Nombre: "Result Display - Long Text"
- Descripción: Muestra la sección de resultados con texto largo para probar el diseño multilínea
- Datos de ejemplo: Texto largo en español
- Formato: QR_CODE

#### 4. Permission Denied Content (Contenido de Permiso Denegado)

**Preview: `PreviewPermissionDeniedContentRationale`**
- Nombre: "Permission Denied - Rationale"
- Descripción: Muestra el mensaje cuando se debe mostrar el razonamiento del permiso
- Estado: shouldShowRationale = true
- Tema: Oscuro

**Preview: `PreviewPermissionDeniedContentNoRationale`**
- Nombre: "Permission Denied - No Rationale"
- Descripción: Muestra el mensaje cuando NO se debe mostrar el razonamiento del permiso
- Estado: shouldShowRationale = false
- Tema: Oscuro

**Preview: `PreviewPermissionDeniedContentLight`**
- Nombre: "Permission Denied - Light Theme"
- Descripción: Muestra el mensaje de permiso denegado en tema claro
- Estado: shouldShowRationale = true
- Tema: Claro

## Cómo Visualizar los Previews

### En Android Studio

1. Abre el archivo `ScannerScreen.kt`
2. Activa el panel de previews:
   - **Menú**: View → Tool Windows → Split/Design
   - **Atajo**: Selecciona "Split" o "Design" en la parte superior derecha del editor
3. Los previews se renderizarán automáticamente
4. Puedes interactuar con ellos usando los controles del panel de previews

### Opciones del Panel de Previews

- **Refresh**: Refresca todos los previews
- **Deploy to Device**: Despliega un preview específico en un dispositivo o emulador
- **Interactive Mode**: Permite interactuar con los previews (algunos elementos)
- **Zoom**: Ajusta el nivel de zoom de los previews
- **Grid/List View**: Cambia entre vista de cuadrícula o lista

#### 5. Scanner Content (Pantalla Completa) - 7 variantes

**Preview: `PreviewScannerContentNoResult`**
- Nombre: "Scanner Content - Sin Resultado"
- Descripción: Muestra el layout completo sin código escaneado
- Estado: Permisos concedidos, sin resultado, controles por defecto
- Incluye: Placeholder de cámara, controles, sección de resultados vacía

**Preview: `PreviewScannerContentWithQR`**
- Nombre: "Scanner Content - Con QR Escaneado"
- Descripción: Muestra el layout completo con un código QR escaneado
- Datos de ejemplo: URL de producto
- Formato: QR_CODE

**Preview: `PreviewScannerContentFlashOn`**
- Nombre: "Scanner Content - Flash Activado"
- Descripción: Muestra el layout completo con el flash activado
- Estado: Flash ON, sin resultado

**Preview: `PreviewScannerContentWithBarcode`**
- Nombre: "Scanner Content - Con Código de Barras"
- Descripción: Muestra el layout completo con un código de barras EAN-13
- Datos de ejemplo: ISBN de libro
- Formato: EAN_13

**Preview: `PreviewScannerContentPermissionDenied`**
- Nombre: "Scanner Content - Permiso Denegado"
- Descripción: Muestra el layout completo cuando el permiso es denegado
- Estado: Permiso denegado con rationale

**Preview: `PreviewScannerContentLightTheme`**
- Nombre: "Scanner Content - Tema Claro"
- Descripción: Muestra el layout completo en tema claro
- Estado: Con resultado escaneado, flash ON, auto-focus OFF
- Tema: Claro

**Preview: `PreviewScannerContentAllControlsOff`**
- Nombre: "Scanner Content - Todos los Controles OFF"
- Descripción: Muestra el layout completo con todos los controles desactivados
- Estado: Flash OFF, Auto-focus OFF, sin resultado

## Notas Importantes

### Composables Sin Preview

Los siguientes composables NO tienen preview por razones técnicas:

1. **`ScannerScreen`** (Pantalla Principal)
   - Requiere permisos de cámara en tiempo real
   - Depende de CameraX que no funciona en previews
   - Usa el `ScannerViewModel` que requiere contexto de Android
   - **Solución**: Se refactorizó el contenido a `ScannerContent` que SÍ tiene previews

2. **`CameraPreview`** (Vista de Cámara)
   - Usa AndroidView con CameraX
   - Requiere hardware de cámara real
   - No se puede simular en previews
   - **Solución**: Se usa un `CameraPlaceholder` en los previews de `ScannerContent`

### Refactorización de Arquitectura

El código fue refactorizado para separar la lógica de presentación:

- **`ScannerScreen`**: Composable principal que maneja permisos y ViewModel
- **`ScannerContent`**: Composable de presentación que recibe el contenido de la cámara como parámetro
- **`CameraPlaceholder`**: Composable visual que simula la cámara en los previews

Esta arquitectura permite:
✅ Previsualizar el diseño completo sin ejecutar la app
✅ Mejor separación de responsabilidades
✅ Más fácil de mantener y testear
✅ Componentes más reutilizables

### Recomendaciones

- Los previews se actualizan automáticamente al guardar cambios
- Si un preview no se muestra correctamente, usa el botón "Refresh"
- Los previews consumen recursos; ciérralos si no los estás usando
- Usa nombres descriptivos para los previews para facilitar su identificación

## Próximas Mejoras

Posibles mejoras futuras para los previews:

1. Agregar más variantes de temas (diferentes tamaños de fuente, diferentes colores)
2. Agregar previews para diferentes tamaños de pantalla
3. Agregar previews para estados de error específicos
4. Agregar previews para diferentes idiomas

## Mantenimiento

Al agregar nuevos composables al proyecto:

1. Considera si el composable puede tener un preview útil
2. Si es posible, crea al menos un preview básico
3. Si el composable tiene múltiples estados, crea un preview para cada estado principal
4. Usa nombres descriptivos siguiendo el patrón: `Preview[ComponentName][VariantDescription]`
5. Actualiza este documento con los nuevos previews agregados

