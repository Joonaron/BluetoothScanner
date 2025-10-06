package com.example.bluetoothscanner.ui

data class UiState(
    val foundDevices: List<BluetoothInfo> = emptyList(),
    val isScanning: Boolean = false
)