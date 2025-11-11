package com.example.nativecomposescanner.data.mapper

import com.example.nativecomposescanner.domain.model.BarcodeFormat
import com.example.nativecomposescanner.domain.model.BarcodeResult
import com.google.mlkit.vision.barcode.common.Barcode

/**
 * Mapper to convert MLKit Barcode to domain BarcodeResult
 */
object BarcodeMapper {

    fun toDomain(barcode: Barcode): BarcodeResult {
        return BarcodeResult(
            rawValue = barcode.rawValue ?: "",
            format = mapBarcodeFormat(barcode.format),
            displayValue = barcode.displayValue ?: barcode.rawValue ?: ""
        )
    }

    private fun mapBarcodeFormat(format: Int): BarcodeFormat {
        return when (format) {
            Barcode.FORMAT_QR_CODE -> BarcodeFormat.QR_CODE
            Barcode.FORMAT_CODE_128 -> BarcodeFormat.CODE_128
            Barcode.FORMAT_CODE_39 -> BarcodeFormat.CODE_39
            Barcode.FORMAT_CODE_93 -> BarcodeFormat.CODE_93
            Barcode.FORMAT_CODABAR -> BarcodeFormat.CODABAR
            Barcode.FORMAT_EAN_8 -> BarcodeFormat.EAN_8
            Barcode.FORMAT_EAN_13 -> BarcodeFormat.EAN_13
            Barcode.FORMAT_UPC_A -> BarcodeFormat.UPC_A
            Barcode.FORMAT_UPC_E -> BarcodeFormat.UPC_E
            Barcode.FORMAT_DATA_MATRIX -> BarcodeFormat.DATA_MATRIX
            Barcode.FORMAT_PDF417 -> BarcodeFormat.PDF_417
            Barcode.FORMAT_AZTEC -> BarcodeFormat.AZTEC
            else -> BarcodeFormat.UNKNOWN
        }
    }
}

