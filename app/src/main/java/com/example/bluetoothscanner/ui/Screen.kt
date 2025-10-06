package com.example.bluetoothscanner.ui

import android.bluetooth.BluetoothManager

import android.Manifest
import android.content.Context
import android.content.Context.BLUETOOTH_SERVICE
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun Screen(viewModel: BluetoothViewModel = viewModel()) {
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            val allGranted = permissions.values.all { it }
            if (allGranted) {
                val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
                val scanner = bluetoothManager.adapter.bluetoothLeScanner
                viewModel.scanDevices(scanner)
            } else {
                Toast.makeText(context, "Bluetooth permissions denied", Toast.LENGTH_SHORT).show()
            }
        }
    )

    Column {
        Button(onClick = {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }) {
            Text("Scan Devices")
        }

        BluetoothText(viewModel)
    }
}
@Composable
fun BluetoothText(viewModel: BluetoothViewModel){
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn {
        items(uiState.foundDevices){ device ->
            val textColor = if (device.isConnectable) Color.Black else Color.Gray
            Text(text = "${device.deviceName?: ""} - ${device.macAddress} - ${device.rssi}",
                color = textColor)
        }
    }


}