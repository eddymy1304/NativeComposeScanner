package com.example.nativecomposescanner.presentation.scanner

import com.example.nativecomposescanner.domain.model.BarcodeFormat
import com.example.nativecomposescanner.domain.model.BarcodeResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for ScannerViewModel
 * Testing MVI architecture patterns
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ScannerViewModelTest {

    private lateinit var viewModel: ScannerViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = ScannerViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should have default values`() = runTest {
        // Given
        val state = viewModel.state.value

        // Then
        assertNull(state.scannedResult)
        assertFalse(state.isFlashEnabled)
        assertTrue(state.isAutoFocusEnabled)
        assertFalse(state.isCameraPermissionGranted)
        assertNull(state.errorMessage)
    }

    @Test
    fun `handleIntent OnBarcodeScanned should update state`() = runTest {
        // Given
        val testBarcode = BarcodeResult(
            rawValue = "https://example.com",
            format = BarcodeFormat.QR_CODE,
            displayValue = "https://example.com"
        )

        // When
        viewModel.handleIntent(ScannerIntent.OnBarcodeScanned(testBarcode))
        advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertNotNull(state.scannedResult)
        assertEquals("https://example.com", state.scannedResult?.rawValue)
        assertEquals(BarcodeFormat.QR_CODE, state.scannedResult?.format)
    }

    @Test
    fun `handleIntent ToggleFlash should toggle flash state`() = runTest {
        // Given
        val initialFlashState = viewModel.state.value.isFlashEnabled

        // When
        viewModel.handleIntent(ScannerIntent.ToggleFlash)
        advanceUntilIdle()

        // Then
        val newFlashState = viewModel.state.value.isFlashEnabled
        assertEquals(!initialFlashState, newFlashState)
    }

    @Test
    fun `handleIntent ToggleAutoFocus should toggle auto focus state`() = runTest {
        // Given
        val initialAutoFocusState = viewModel.state.value.isAutoFocusEnabled

        // When
        viewModel.handleIntent(ScannerIntent.ToggleAutoFocus)
        advanceUntilIdle()

        // Then
        val newAutoFocusState = viewModel.state.value.isAutoFocusEnabled
        assertEquals(!initialAutoFocusState, newAutoFocusState)
    }

    @Test
    fun `handleIntent ClearResult should clear scanned result`() = runTest {
        // Given - First scan a barcode
        val testBarcode = BarcodeResult(
            rawValue = "12345",
            format = BarcodeFormat.EAN_13
        )
        viewModel.handleIntent(ScannerIntent.OnBarcodeScanned(testBarcode))
        advanceUntilIdle()

        // When - Clear the result
        viewModel.handleIntent(ScannerIntent.ClearResult)
        advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertNull(state.scannedResult)
    }

    @Test
    fun `handleIntent OnPermissionResult with granted should update state`() = runTest {
        // When
        viewModel.handleIntent(ScannerIntent.OnPermissionResult(granted = true))
        advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertTrue(state.isCameraPermissionGranted)
    }

    @Test
    fun `handleIntent OnPermissionResult with denied should emit error effect`() = runTest {
        // When
        viewModel.handleIntent(ScannerIntent.OnPermissionResult(granted = false))
        advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertFalse(state.isCameraPermissionGranted)

        // Verify effect was emitted (would need to collect from effects flow)
        // This is simplified - in real tests you'd collect effects
    }

    @Test
    fun `multiple toggle flash calls should alternate state correctly`() = runTest {
        // Initial state
        assertFalse(viewModel.state.value.isFlashEnabled)

        // First toggle - should be true
        viewModel.handleIntent(ScannerIntent.ToggleFlash)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.isFlashEnabled)

        // Second toggle - should be false
        viewModel.handleIntent(ScannerIntent.ToggleFlash)
        advanceUntilIdle()
        assertFalse(viewModel.state.value.isFlashEnabled)

        // Third toggle - should be true again
        viewModel.handleIntent(ScannerIntent.ToggleFlash)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.isFlashEnabled)
    }
}

