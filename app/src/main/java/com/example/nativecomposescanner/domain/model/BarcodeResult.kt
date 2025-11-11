package com.example.nativecomposescanner.domain.model

/**
 * Domain model representing a scanned barcode result
 */
data class BarcodeResult(
    val rawValue: String,
    val format: BarcodeFormat,
    val displayValue: String = rawValue
)

enum class BarcodeFormat {
    QR_CODE,
    CODE_128,
    CODE_39,
    CODE_93,
    CODABAR,
    EAN_8,
    EAN_13,
    UPC_A,
    UPC_E,
    DATA_MATRIX,
    PDF_417,
    AZTEC,
    UNKNOWN
}

