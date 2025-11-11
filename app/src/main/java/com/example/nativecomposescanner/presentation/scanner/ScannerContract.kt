package com.example.nativecomposescanner.presentation.scanner

import com.example.nativecomposescanner.domain.model.BarcodeResult

/**
 * MVI State for the Scanner Screen
 */
data class ScannerState(
    val scannedResult: BarcodeResult? = null,
    val isFlashEnabled: Boolean = false,
    val isAutoFocusEnabled: Boolean = true,
    val isCameraPermissionGranted: Boolean = false,
    val errorMessage: String? = null
)

/**
 * MVI Intent/Action for the Scanner Screen
 */
sealed interface ScannerIntent {
    data class OnBarcodeScanned(val result: BarcodeResult) : ScannerIntent
    object ToggleFlash : ScannerIntent
    object ToggleAutoFocus : ScannerIntent
    object ClearResult : ScannerIntent
    data class OnPermissionResult(val granted: Boolean) : ScannerIntent
}

/**
 * MVI Side Effects for the Scanner Screen
 */
sealed interface ScannerEffect {
    data class ShowError(val message: String) : ScannerEffect
    object VibrateOnScan : ScannerEffect
}

