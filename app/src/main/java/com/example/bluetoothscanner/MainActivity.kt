package com.example.bluetoothscanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.example.bluetoothscanner.ui.theme.BluetoothScannerTheme
import com.example.bluetoothscanner.ui.Screen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        setContent {
            BluetoothScannerTheme {
                Screen()
            }
        }
    }
}