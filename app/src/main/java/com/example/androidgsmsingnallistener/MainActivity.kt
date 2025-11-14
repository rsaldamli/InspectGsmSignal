package com.example.androidgsmsingnallistener

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.telephony.PhoneStateListener
import android.telephony.SignalStrength
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.example.androidgsmsingnallistener.ui.theme.AndroidGsmSingnalListenerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SignalViewModel by viewModels()
    private lateinit var telephonyManager: TelephonyManager
    private var signalStrengthCallback: TelephonyCallback? = null
    private var phoneStateListener: PhoneStateListener? = null

    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true && permissions[Manifest.permission.READ_PHONE_STATE] == true) {
            startSignalListener()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionsLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.READ_PHONE_STATE))
        } else {
            startSignalListener()
        }

        setContent {
            AndroidGsmSingnalListenerTheme {
                val signalLevel by viewModel.signalLevel.collectAsState()
                val rawSignal by viewModel.rawSignal.collectAsState()
                val networkDetails by viewModel.networkDetails.collectAsState()
                val logEntries by viewModel.logEntries.collectAsState()

                SignalStrengthScreen(
                    signalLevel = signalLevel,
                    rawSignal = rawSignal,
                    networkDetails = networkDetails,
                    logEntries = logEntries
                )
            }
        }
    }

    private fun startSignalListener() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            registerTelephonyCallback()
        } else {
            startLegacySignalListener()
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun registerTelephonyCallback() {
        signalStrengthCallback = object : TelephonyCallback(), TelephonyCallback.SignalStrengthsListener {
            override fun onSignalStrengthsChanged(signalStrength: SignalStrength) {
                handleSignalStrengthChange(signalStrength)
            }
        }
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            signalStrengthCallback?.let { telephonyManager.registerTelephonyCallback(mainExecutor, it) }
        }
    }

    @Suppress("DEPRECATION")
    private fun startLegacySignalListener() {
        phoneStateListener = object : PhoneStateListener() {
            override fun onSignalStrengthsChanged(signalStrength: SignalStrength?) {
                super.onSignalStrengthsChanged(signalStrength)
                signalStrength?.let { handleSignalStrengthChange(it) }
            }
        }
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            phoneStateListener?.let { telephonyManager.listen(it, PhoneStateListener.LISTEN_SIGNAL_STRENGTHS) }
        }
    }

    @SuppressLint("MissingPermission")
    private fun handleSignalStrengthChange(signalStrength: SignalStrength) {
        val dbm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            signalStrength.cellSignalStrengths.firstOrNull()?.dbm ?: 0
        } else {
            @Suppress("DEPRECATION")
            signalStrength.gsmSignalStrength
        }
        viewModel.updateSignalStrength(dbm)

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            telephonyManager.allCellInfo?.firstOrNull()?.let { cellInfo ->
                val operatorName = telephonyManager.networkOperatorName
                val networkType = getNetworkType(telephonyManager.dataNetworkType)
                viewModel.updateCellInfo(cellInfo, operatorName, networkType)
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun getNetworkType(networkTypeVal: Int): String {
        return when (networkTypeVal) {
            TelephonyManager.NETWORK_TYPE_GPRS, TelephonyManager.NETWORK_TYPE_EDGE, TelephonyManager.NETWORK_TYPE_CDMA, TelephonyManager.NETWORK_TYPE_1xRTT, TelephonyManager.NETWORK_TYPE_IDEN -> "2G"
            TelephonyManager.NETWORK_TYPE_UMTS, TelephonyManager.NETWORK_TYPE_EVDO_0, TelephonyManager.NETWORK_TYPE_EVDO_A, TelephonyManager.NETWORK_TYPE_HSDPA, TelephonyManager.NETWORK_TYPE_HSUPA, TelephonyManager.NETWORK_TYPE_HSPA, TelephonyManager.NETWORK_TYPE_EVDO_B, TelephonyManager.NETWORK_TYPE_EHRPD, TelephonyManager.NETWORK_TYPE_HSPAP -> "3G"
            TelephonyManager.NETWORK_TYPE_LTE -> "4G"
            TelephonyManager.NETWORK_TYPE_NR -> "5G"
            else -> "Unknown"
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            signalStrengthCallback?.let { telephonyManager.unregisterTelephonyCallback(it) }
        } else {
            @Suppress("DEPRECATION")
            phoneStateListener?.let { telephonyManager.listen(it, PhoneStateListener.LISTEN_NONE) }
        }
    }
}

@Composable
fun SignalStrengthScreen(
    signalLevel: Int,
    rawSignal: Int,
    networkDetails: NetworkDetails,
    logEntries: List<LogEntry>
) {
    val context = LocalContext.current
    val soundPlayer = remember { SoundPlayer(context) }

    LaunchedEffect(signalLevel) {
        soundPlayer.playSoundForSignalLevel(signalLevel)
    }

    DisposableEffect(Unit) {
        onDispose {
            soundPlayer.release()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SignalBars(signalLevel = signalLevel)
        Spacer(modifier = Modifier.height(24.dp))
        NetworkInfoTable(networkDetails = networkDetails, rawSignal = rawSignal)
        Spacer(modifier = Modifier.height(24.dp))
        LogBox(logEntries = logEntries)
    }
}

@Composable
fun LogBox(logEntries: List<LogEntry>) {
    val listState = rememberLazyListState()
    LaunchedEffect(logEntries.size) {
        if (logEntries.isNotEmpty()) {
            listState.animateScrollToItem(logEntries.size - 1)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        items(logEntries) { entry ->
            Text(text = "${entry.timestamp}: ${entry.message}")
        }
    }
}

@Composable
fun NetworkInfoTable(networkDetails: NetworkDetails, rawSignal: Int) {
    Column(horizontalAlignment = Alignment.Start, modifier = Modifier.fillMaxWidth()) {
        NetworkDetailRow("Operator", networkDetails.operatorName)
        NetworkDetailRow("Network Type", networkDetails.networkType)
        NetworkDetailRow("Signal Strength", "$rawSignal dBm")
        NetworkDetailRow("MCC", networkDetails.mcc)
        NetworkDetailRow("MNC", networkDetails.mnc)
        NetworkDetailRow("Cell ID", networkDetails.cellId)
        NetworkDetailRow("LAC/TAC", networkDetails.lac)
    }
}

@Composable
fun NetworkDetailRow(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = "$label:", modifier = Modifier.width(140.dp))
        Text(text = value)
    }
}

@Composable
fun SignalBars(signalLevel: Int) {
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.height(180.dp)) {
        (1..10).forEach { i ->
            val barHeight = (i * 15).dp
            val barColor = if (i <= signalLevel) {
                when {
                    signalLevel <= 3 -> Color.Red
                    signalLevel <= 7 -> Color.Yellow
                    else -> Color.Green
                }
            } else {
                Color.LightGray
            }

            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(barHeight)
                    .background(color = barColor, shape = RoundedCornerShape(4.dp))
            )
        }
    }
}
