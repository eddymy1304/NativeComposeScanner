package com.example.nativecomposescanner.presentation.scanner

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nativecomposescanner.presentation.scanner.components.CameraPreview
import com.example.nativecomposescanner.ui.theme.NativeComposeScannerTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale

/**
 * Main Scanner Screen following MVI architecture
 */
@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    viewModel: ScannerViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Camera permission handling
    val cameraPermissionState = rememberPermissionState(
        permission = Manifest.permission.CAMERA
    ) { granted ->
        viewModel.handleIntent(ScannerIntent.OnPermissionResult(granted))
    }

    // Handle side effects
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ScannerEffect.VibrateOnScan -> {
                    vibrateDevice(context)
                }
                is ScannerEffect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    // Request permission on first composition
    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        } else {
            viewModel.handleIntent(ScannerIntent.OnPermissionResult(true))
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Escáner QR/Código de Barras") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        ScannerContent(
            isPermissionGranted = cameraPermissionState.status.isGranted,
            shouldShowRationale = cameraPermissionState.status.shouldShowRationale,
            scannedResult = state.scannedResult,
            isFlashEnabled = state.isFlashEnabled,
            isAutoFocusEnabled = state.isAutoFocusEnabled,
            cameraPreviewContent = {
                CameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    cameraScanner = viewModel.getCameraScanner(),
                    onBarcodeScanned = { result ->
                        viewModel.handleIntent(ScannerIntent.OnBarcodeScanned(result))
                    }
                )
            },
            onFlashToggle = { viewModel.handleIntent(ScannerIntent.ToggleFlash) },
            onAutoFocusToggle = { viewModel.handleIntent(ScannerIntent.ToggleAutoFocus) },
            onClearResult = { viewModel.handleIntent(ScannerIntent.ClearResult) },
            onRequestPermission = { cameraPermissionState.launchPermissionRequest() },
            modifier = Modifier.padding(paddingValues)
        )
    }
}

/**
 * Main content composable - can be previewed without camera dependencies
 */
@Composable
private fun ScannerContent(
    isPermissionGranted: Boolean,
    shouldShowRationale: Boolean,
    scannedResult: com.example.nativecomposescanner.domain.model.BarcodeResult?,
    isFlashEnabled: Boolean,
    isAutoFocusEnabled: Boolean,
    cameraPreviewContent: @Composable () -> Unit,
    onFlashToggle: () -> Unit,
    onAutoFocusToggle: () -> Unit,
    onClearResult: () -> Unit,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Camera Preview Section (Middle part)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
        ) {
            if (isPermissionGranted) {
                cameraPreviewContent()

                // Camera controls overlay
                CameraControlsOverlay(
                    isFlashEnabled = isFlashEnabled,
                    isAutoFocusEnabled = isAutoFocusEnabled,
                    onFlashToggle = onFlashToggle,
                    onAutoFocusToggle = onAutoFocusToggle
                )
            } else {
                // Permission denied UI
                PermissionDeniedContent(
                    shouldShowRationale = shouldShowRationale,
                    onRequestPermission = onRequestPermission
                )
            }
        }

        // Result Display Section (Bottom part)
        ResultDisplaySection(
            scannedResult = scannedResult,
            onClear = onClearResult,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}

@Composable
private fun CameraControlsOverlay(
    isFlashEnabled: Boolean,
    isAutoFocusEnabled: Boolean,
    onFlashToggle: () -> Unit,
    onAutoFocusToggle: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Flash button (top right)
        FloatingActionButton(
            onClick = onFlashToggle,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(56.dp),
            containerColor = if (isFlashEnabled) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surface
            }
        ) {
            Icon(
                imageVector = if (isFlashEnabled) Icons.Filled.Star else Icons.Outlined.Star,
                contentDescription = "Toggle Flash",
                tint = if (isFlashEnabled) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }

        // Auto focus button (top left)
        FloatingActionButton(
            onClick = onAutoFocusToggle,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .size(56.dp),
            containerColor = if (isAutoFocusEnabled) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surface
            }
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Toggle Auto Focus",
                tint = if (isAutoFocusEnabled) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }

        // Scan area indicator (center)
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(250.dp)
                .background(Color.Transparent)
                .clip(RoundedCornerShape(16.dp))
        ) {
            // Corner indicators
            ScannerCornerIndicators()
        }
    }
}

@Composable
private fun ScannerCornerIndicators() {
    val cornerSize = 40.dp
    val cornerThickness = 4.dp
    val cornerColor = MaterialTheme.colorScheme.primary

    Box(modifier = Modifier.fillMaxSize()) {
        // Top Left
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(cornerSize)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(cornerThickness)
                    .background(cornerColor)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .fillMaxWidth(cornerThickness / cornerSize)
                    .background(cornerColor)
            )
        }

        // Top Right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(cornerSize)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(cornerThickness)
                    .background(cornerColor)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .fillMaxSize()
                    .fillMaxWidth(cornerThickness / cornerSize)
                    .background(cornerColor)
            )
        }

        // Bottom Left
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(cornerSize)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(cornerThickness)
                    .background(cornerColor)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .fillMaxWidth(cornerThickness / cornerSize)
                    .background(cornerColor)
            )
        }

        // Bottom Right
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(cornerSize)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .fillMaxWidth()
                    .height(cornerThickness)
                    .background(cornerColor)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .fillMaxSize()
                    .fillMaxWidth(cornerThickness / cornerSize)
                    .background(cornerColor)
            )
        }
    }
}

@Composable
private fun ResultDisplaySection(
    scannedResult: com.example.nativecomposescanner.domain.model.BarcodeResult?,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Resultado del Escaneo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                if (scannedResult != null) {
                    IconButton(onClick = onClear) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Limpiar resultado"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (scannedResult != null) {
                Text(
                    text = "Formato: ${scannedResult.format.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = scannedResult.displayValue,
                    onValueChange = { },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Contenido") },
                    maxLines = 3
                )
            } else {
                Text(
                    text = "Apunta la cámara a un código QR o código de barras",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PermissionDeniedContent(
    shouldShowRationale: Boolean,
    onRequestPermission: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (shouldShowRationale) {
                "La cámara es necesaria para escanear códigos QR y códigos de barras."
            } else {
                "Se requiere permiso de cámara para usar esta función."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(16.dp))

        androidx.compose.material3.Button(onClick = onRequestPermission) {
            Text("Conceder Permiso")
        }
    }
}

private fun vibrateDevice(context: Context) {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
}

// ============================================
// PREVIEWS
// ============================================

@Preview(name = "Camera Controls - Flash Off", showBackground = true)
@Composable
private fun PreviewCameraControlsOverlayFlashOff() {
    NativeComposeScannerTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            CameraControlsOverlay(
                isFlashEnabled = false,
                isAutoFocusEnabled = true,
                onFlashToggle = {},
                onAutoFocusToggle = {}
            )
        }
    }
}

@Preview(name = "Camera Controls - Flash On", showBackground = true)
@Composable
private fun PreviewCameraControlsOverlayFlashOn() {
    NativeComposeScannerTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            CameraControlsOverlay(
                isFlashEnabled = true,
                isAutoFocusEnabled = true,
                onFlashToggle = {},
                onAutoFocusToggle = {}
            )
        }
    }
}

@Preview(name = "Camera Controls - Auto Focus Off", showBackground = true)
@Composable
private fun PreviewCameraControlsOverlayAutoFocusOff() {
    NativeComposeScannerTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            CameraControlsOverlay(
                isFlashEnabled = false,
                isAutoFocusEnabled = false,
                onFlashToggle = {},
                onAutoFocusToggle = {}
            )
        }
    }
}

@Preview(name = "Scanner Corner Indicators", showBackground = true)
@Composable
private fun PreviewScannerCornerIndicators() {
    NativeComposeScannerTheme {
        Box(
            modifier = Modifier
                .size(250.dp)
                .background(Color.Black)
        ) {
            ScannerCornerIndicators()
        }
    }
}

@Preview(name = "Result Display - Empty", showBackground = true)
@Composable
private fun PreviewResultDisplaySectionEmpty() {
    NativeComposeScannerTheme {
        ResultDisplaySection(
            scannedResult = null,
            onClear = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}

@Preview(name = "Result Display - QR Code", showBackground = true)
@Composable
private fun PreviewResultDisplaySectionQRCode() {
    NativeComposeScannerTheme {
        ResultDisplaySection(
            scannedResult = com.example.nativecomposescanner.domain.model.BarcodeResult(
                rawValue = "https://www.example.com",
                displayValue = "https://www.example.com",
                format = com.example.nativecomposescanner.domain.model.BarcodeFormat.QR_CODE
            ),
            onClear = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}

@Preview(name = "Result Display - Barcode", showBackground = true)
@Composable
private fun PreviewResultDisplaySectionBarcode() {
    NativeComposeScannerTheme {
        ResultDisplaySection(
            scannedResult = com.example.nativecomposescanner.domain.model.BarcodeResult(
                rawValue = "1234567890123",
                displayValue = "1234567890123",
                format = com.example.nativecomposescanner.domain.model.BarcodeFormat.EAN_13
            ),
            onClear = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}

@Preview(name = "Result Display - Long Text", showBackground = true)
@Composable
private fun PreviewResultDisplaySectionLongText() {
    NativeComposeScannerTheme {
        ResultDisplaySection(
            scannedResult = com.example.nativecomposescanner.domain.model.BarcodeResult(
                rawValue = "Este es un texto muy largo que debería verse como múltiples líneas en la preview del resultado escaneado para probar el diseño",
                displayValue = "Este es un texto muy largo que debería verse como múltiples líneas en la preview del resultado escaneado para probar el diseño",
                format = com.example.nativecomposescanner.domain.model.BarcodeFormat.QR_CODE
            ),
            onClear = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}

@Preview(name = "Permission Denied - Rationale", showBackground = true)
@Composable
private fun PreviewPermissionDeniedContentRationale() {
    NativeComposeScannerTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            PermissionDeniedContent(
                shouldShowRationale = true,
                onRequestPermission = {}
            )
        }
    }
}

@Preview(name = "Permission Denied - No Rationale", showBackground = true)
@Composable
private fun PreviewPermissionDeniedContentNoRationale() {
    NativeComposeScannerTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            PermissionDeniedContent(
                shouldShowRationale = false,
                onRequestPermission = {}
            )
        }
    }
}

@Preview(name = "Permission Denied - Light Theme", showBackground = true)
@Composable
private fun PreviewPermissionDeniedContentLight() {
    NativeComposeScannerTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            PermissionDeniedContent(
                shouldShowRationale = true,
                onRequestPermission = {}
            )
        }
    }
}

// Nota: El ScannerScreen principal no tiene preview porque depende de permisos y cámara en tiempo real

// ============================================
// SCANNER CONTENT PREVIEWS (Pantalla Completa)
// ============================================

/**
 * Placeholder de cámara para previews
 */
@Composable
private fun CameraPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.DarkGray),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Vista de Cámara",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }
    }
}

@Preview(name = "Scanner Content - Sin Resultado", showBackground = true)
@Composable
private fun PreviewScannerContentNoResult() {
    NativeComposeScannerTheme {
        ScannerContent(
            isPermissionGranted = true,
            shouldShowRationale = false,
            scannedResult = null,
            isFlashEnabled = false,
            isAutoFocusEnabled = true,
            cameraPreviewContent = { CameraPlaceholder() },
            onFlashToggle = {},
            onAutoFocusToggle = {},
            onClearResult = {},
            onRequestPermission = {}
        )
    }
}

@Preview(name = "Scanner Content - Con QR Escaneado", showBackground = true)
@Composable
private fun PreviewScannerContentWithQR() {
    NativeComposeScannerTheme {
        ScannerContent(
            isPermissionGranted = true,
            shouldShowRationale = false,
            scannedResult = com.example.nativecomposescanner.domain.model.BarcodeResult(
                rawValue = "https://www.example.com/producto/12345",
                displayValue = "https://www.example.com/producto/12345",
                format = com.example.nativecomposescanner.domain.model.BarcodeFormat.QR_CODE
            ),
            isFlashEnabled = false,
            isAutoFocusEnabled = true,
            cameraPreviewContent = { CameraPlaceholder() },
            onFlashToggle = {},
            onAutoFocusToggle = {},
            onClearResult = {},
            onRequestPermission = {}
        )
    }
}

@Preview(name = "Scanner Content - Flash Activado", showBackground = true)
@Composable
private fun PreviewScannerContentFlashOn() {
    NativeComposeScannerTheme {
        ScannerContent(
            isPermissionGranted = true,
            shouldShowRationale = false,
            scannedResult = null,
            isFlashEnabled = true,
            isAutoFocusEnabled = true,
            cameraPreviewContent = { CameraPlaceholder() },
            onFlashToggle = {},
            onAutoFocusToggle = {},
            onClearResult = {},
            onRequestPermission = {}
        )
    }
}

@Preview(name = "Scanner Content - Con Código de Barras", showBackground = true)
@Composable
private fun PreviewScannerContentWithBarcode() {
    NativeComposeScannerTheme {
        ScannerContent(
            isPermissionGranted = true,
            shouldShowRationale = false,
            scannedResult = com.example.nativecomposescanner.domain.model.BarcodeResult(
                rawValue = "9780134685991",
                displayValue = "9780134685991",
                format = com.example.nativecomposescanner.domain.model.BarcodeFormat.EAN_13
            ),
            isFlashEnabled = false,
            isAutoFocusEnabled = true,
            cameraPreviewContent = { CameraPlaceholder() },
            onFlashToggle = {},
            onAutoFocusToggle = {},
            onClearResult = {},
            onRequestPermission = {}
        )
    }
}

@Preview(name = "Scanner Content - Permiso Denegado", showBackground = true)
@Composable
private fun PreviewScannerContentPermissionDenied() {
    NativeComposeScannerTheme {
        ScannerContent(
            isPermissionGranted = false,
            shouldShowRationale = true,
            scannedResult = null,
            isFlashEnabled = false,
            isAutoFocusEnabled = true,
            cameraPreviewContent = { CameraPlaceholder() },
            onFlashToggle = {},
            onAutoFocusToggle = {},
            onClearResult = {},
            onRequestPermission = {}
        )
    }
}

@Preview(name = "Scanner Content - Tema Claro", showBackground = true)
@Composable
private fun PreviewScannerContentLightTheme() {
    NativeComposeScannerTheme(darkTheme = false) {
        ScannerContent(
            isPermissionGranted = true,
            shouldShowRationale = false,
            scannedResult = com.example.nativecomposescanner.domain.model.BarcodeResult(
                rawValue = "Texto escaneado desde QR",
                displayValue = "Texto escaneado desde QR",
                format = com.example.nativecomposescanner.domain.model.BarcodeFormat.QR_CODE
            ),
            isFlashEnabled = true,
            isAutoFocusEnabled = false,
            cameraPreviewContent = { CameraPlaceholder() },
            onFlashToggle = {},
            onAutoFocusToggle = {},
            onClearResult = {},
            onRequestPermission = {}
        )
    }
}

@Preview(name = "Scanner Content - Todos los Controles OFF", showBackground = true)
@Composable
private fun PreviewScannerContentAllControlsOff() {
    NativeComposeScannerTheme {
        ScannerContent(
            isPermissionGranted = true,
            shouldShowRationale = false,
            scannedResult = null,
            isFlashEnabled = false,
            isAutoFocusEnabled = false,
            cameraPreviewContent = { CameraPlaceholder() },
            onFlashToggle = {},
            onAutoFocusToggle = {},
            onClearResult = {},
            onRequestPermission = {}
        )
    }
}

