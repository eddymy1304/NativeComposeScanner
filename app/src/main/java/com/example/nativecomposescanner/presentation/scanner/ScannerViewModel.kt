package com.example.nativecomposescanner.presentation.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nativecomposescanner.data.scanner.CameraXBarcodeScanner
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel following MVI architecture for Scanner Screen
 */
class ScannerViewModel : ViewModel() {

    private val _state = MutableStateFlow(ScannerState())
    val state: StateFlow<ScannerState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<ScannerEffect>()
    val effects = _effects.asSharedFlow()

    private val cameraScanner = CameraXBarcodeScanner()

    fun handleIntent(intent: ScannerIntent) {
        when (intent) {
            is ScannerIntent.OnBarcodeScanned -> onBarcodeScanned(intent.result)
            is ScannerIntent.ToggleFlash -> toggleFlash()
            is ScannerIntent.ToggleAutoFocus -> toggleAutoFocus()
            is ScannerIntent.ClearResult -> clearResult()
            is ScannerIntent.OnPermissionResult -> onPermissionResult(intent.granted)
        }
    }

    private fun onBarcodeScanned(result: com.example.nativecomposescanner.domain.model.BarcodeResult) {
        _state.update { it.copy(scannedResult = result) }
        viewModelScope.launch {
            _effects.emit(ScannerEffect.VibrateOnScan)
        }
    }

    private fun toggleFlash() {
        val newFlashState = !_state.value.isFlashEnabled
        _state.update { it.copy(isFlashEnabled = newFlashState) }
        cameraScanner.enableFlash(newFlashState)
    }

    private fun toggleAutoFocus() {
        val newAutoFocusState = !_state.value.isAutoFocusEnabled
        _state.update { it.copy(isAutoFocusEnabled = newAutoFocusState) }
        // Auto focus logic is handled automatically by CameraX
    }

    private fun clearResult() {
        _state.update { it.copy(scannedResult = null) }
        // Resetear el estado del scanner para permitir escanear otro código
        cameraScanner.resetScanState()
    }

    private fun onPermissionResult(granted: Boolean) {
        _state.update { it.copy(isCameraPermissionGranted = granted) }
        if (!granted) {
            viewModelScope.launch {
                _effects.emit(ScannerEffect.ShowError("Se requiere permiso de cámara"))
            }
        }
    }

    fun getCameraScanner(): CameraXBarcodeScanner = cameraScanner

    override fun onCleared() {
        super.onCleared()
        cameraScanner.shutdown()
    }
}

