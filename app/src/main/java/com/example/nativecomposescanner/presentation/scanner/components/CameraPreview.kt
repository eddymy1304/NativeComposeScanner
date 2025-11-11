package com.example.nativecomposescanner.presentation.scanner.components

import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.nativecomposescanner.data.scanner.CameraXBarcodeScanner
import com.example.nativecomposescanner.domain.model.BarcodeResult

/**
 * Composable that wraps CameraX PreviewView
 */
@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    cameraScanner: CameraXBarcodeScanner,
    onBarcodeScanned: (BarcodeResult) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        modifier = modifier,
        factory = { context ->
            PreviewView(context).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }.also { previewView ->
                cameraScanner.startScanning(
                    lifecycleOwner = lifecycleOwner,
                    previewView = previewView,
                    onBarcodeScanned = onBarcodeScanned
                )
            }
        }
    )
}

