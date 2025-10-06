package com.example.bluetoothscanner.ui


data class BluetoothInfo(
    val deviceName: String?,
    val macAddress: String,
    val rssi: Int,
    val isConnectable: Boolean
)
