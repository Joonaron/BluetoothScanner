package com.example.bluetoothscanner.ui

import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BluetoothViewModel: ViewModel(){
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()
    val scanResults = MutableLiveData<List<ScanResult>>(null)
    val fScanning = MutableLiveData<Boolean>(false)
    val SCAN_PERIOD: Long = 5000
    private val mResults = java.util.HashMap<String, ScanResult>()

    private val leScanCallback: ScanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            super.onScanResult(callbackType, result)
            val device = result.device
            val deviceAddress = device.address
            mResults!![deviceAddress] = result
        }
    }


    fun scanDevices(scanner: BluetoothLeScanner) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = _uiState.value.copy(isScanning = true)

            val mResults = mutableMapOf<String, ScanResult>()

            val callback = object : ScanCallback() {
                override fun onScanResult(callbackType: Int, result: ScanResult) {
                    val deviceAddress = result.device.address
                    mResults[deviceAddress] = result
                }
            }

            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .setReportDelay(0)
                .build()

            try {
                scanner.startScan(null, settings, callback)
                delay(SCAN_PERIOD)
                scanner.stopScan(callback)
            } catch (e: SecurityException) {

                _uiState.value = _uiState.value.copy(isScanning = false)
                return@launch
            }

            val devices = try {
                mResults.values.map { result ->
                    BluetoothInfo(
                        deviceName = result.device.name,
                        macAddress = result.device.address,
                        rssi = result.rssi,
                        isConnectable = result.scanRecord?.advertiseFlags?.let { it and 0x02 != 0 } ?: false
                    )
                }
            } catch (e: SecurityException) {
                emptyList()
            }

            _uiState.value = UiState(foundDevices = devices, isScanning = false)
        }
    }
}