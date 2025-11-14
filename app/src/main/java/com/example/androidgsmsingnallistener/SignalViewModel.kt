package com.example.androidgsmsingnallistener

import android.os.Build
import android.telephony.CellInfo
import android.telephony.CellInfoGsm
import android.telephony.CellInfoLte
import android.telephony.CellInfoNr
import android.telephony.CellInfoWcdma
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class NetworkDetails(
    val operatorName: String = "N/A",
    val networkType: String = "N/A",
    val mcc: String = "N/A",
    val mnc: String = "N/A",
    val cellId: String = "N/A",
    val lac: String = "N/A",
)

data class LogEntry(
    val timestamp: String,
    val message: String
)

class SignalViewModel : ViewModel() {

    private val _signalLevel = MutableStateFlow(0)
    val signalLevel: StateFlow<Int> = _signalLevel

    private val _rawSignal = MutableStateFlow(0)
    val rawSignal: StateFlow<Int> = _rawSignal

    private val _networkDetails = MutableStateFlow(NetworkDetails())
    val networkDetails: StateFlow<NetworkDetails> = _networkDetails

    private val _logEntries = MutableStateFlow<List<LogEntry>>(emptyList())
    val logEntries: StateFlow<List<LogEntry>> = _logEntries

    fun updateSignalStrength(dbm: Int) {
        viewModelScope.launch {
            if (dbm != _rawSignal.value) {
                _rawSignal.value = dbm
            }
            val level = when {
                dbm >= -85 -> 10
                dbm >= -90 -> 9
                dbm >= -95 -> 8
                dbm >= -100 -> 7
                dbm >= -105 -> 6
                dbm >= -110 -> 5
                dbm >= -115 -> 4
                dbm >= -120 -> 3
                dbm >= -125 -> 2
                dbm < -125 -> 1
                else -> 0
            }
            _signalLevel.value = level
        }
    }

    fun updateCellInfo(cellInfo: CellInfo, operatorName: String, networkType: String) {
        viewModelScope.launch {
            val newDetails = when (cellInfo) {
                is CellInfoLte -> {
                    val cellIdentity = cellInfo.cellIdentity
                    NetworkDetails(
                        operatorName = operatorName,
                        networkType = networkType,
                        mcc = cellIdentity.mccString ?: "N/A",
                        mnc = cellIdentity.mncString ?: "N/A",
                        cellId = cellIdentity.ci.toString(),
                        lac = cellIdentity.tac.toString()
                    )
                }
                is CellInfoGsm -> {
                    val cellIdentity = cellInfo.cellIdentity
                    NetworkDetails(
                        operatorName = operatorName,
                        networkType = networkType,
                        mcc = cellIdentity.mccString ?: "N/A",
                        mnc = cellIdentity.mncString ?: "N/A",
                        cellId = cellIdentity.cid.toString(),
                        lac = cellIdentity.lac.toString()
                    )
                }
                is CellInfoWcdma -> {
                    val cellIdentity = cellInfo.cellIdentity
                    NetworkDetails(
                        operatorName = operatorName,
                        networkType = networkType,
                        mcc = cellIdentity.mccString ?: "N/A",
                        mnc = cellIdentity.mncString ?: "N/A",
                        cellId = cellIdentity.cid.toString(),
                        lac = cellIdentity.lac.toString()
                    )
                }
                is CellInfoNr -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val cellIdentity = cellInfo.cellIdentity
                        if (cellIdentity is android.telephony.CellIdentityNr) {
                            NetworkDetails(
                                operatorName = operatorName,
                                networkType = networkType,
                                mcc = cellIdentity.mccString ?: "N/A",
                                mnc = cellIdentity.mncString ?: "N/A",
                                cellId = cellIdentity.nci.toString(),
                                lac = cellIdentity.tac.toString()
                            )
                        } else {
                            _networkDetails.value
                        }
                    } else {
                        _networkDetails.value
                    }
                }
                else -> _networkDetails.value
            }

            if (newDetails != _networkDetails.value) {
                _networkDetails.value = newDetails
                addLogEntry("Network changed to ${newDetails.networkType} on operator ${newDetails.operatorName}")
            }
        }
    }

    private fun addLogEntry(message: String) {
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val newEntry = LogEntry(timestamp, "$message (${rawSignal.value} dBm)")
        val updatedLogs = (_logEntries.value + newEntry).takeLast(100) // Keep last 100 logs
        _logEntries.value = updatedLogs
    }
}