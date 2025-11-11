package com.example.nativecomposescanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.nativecomposescanner.presentation.scanner.ScannerScreen
import com.example.nativecomposescanner.ui.theme.NativeComposeScannerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NativeComposeScannerTheme {
                ScannerScreen()
            }
        }
    }
}
