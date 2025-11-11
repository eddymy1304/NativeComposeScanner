package com.example.nativecomposescanner.domain.repository

import com.example.nativecomposescanner.domain.model.BarcodeResult
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for barcode scanning operations
 */
interface BarcodeScannerRepository {
    /**
     * Scan barcodes from camera frames
     * @return Flow of barcode results
     */
    fun scanBarcodes(): Flow<BarcodeResult>

    /**
     * Enable or disable flash
     */
    suspend fun toggleFlash(enabled: Boolean)

    /**
     * Enable or disable auto focus
     */
    suspend fun toggleAutoFocus(enabled: Boolean)
}

