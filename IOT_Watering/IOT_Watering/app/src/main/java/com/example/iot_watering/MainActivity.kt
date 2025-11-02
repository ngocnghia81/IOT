package com.example.iot_watering

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.iot_watering.ui.theme.IOT_WateringTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        enableEdgeToEdge()
        setContent {
            IOT_WateringTheme {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    modifier = Modifier
                        .fillMaxSize()

                ) { innerPadding ->
                    MyApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }


}


@Composable
fun MyApp(modifier: Modifier = Modifier) {
    val viewModel: AppViewModel = viewModel()
    val isLoggedIn = viewModel.loginState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    when {
        isLoading -> {
            // 🔸 Hiển thị màn hình loading toàn phần
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                CircularProgressIndicator(color = Color.Black)
                androidx.compose.material3.Text(
                    text = "Đang đăng nhập...",
                    color = Color.Black,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }

        !isLoggedIn.value -> {
            LoginScreen(
                error = error,
                onButtonClick = { username, pass ->
                    viewModel.checkLogin(username, pass)
                },
            )
        }

        else -> {
            MainContent()
        }
    }
}


@Composable
fun MainContent(modifier: Modifier = Modifier) {
    val viewModel: AppViewModel = viewModel()
    val tempValue by viewModel.tempValue.collectAsState()
    val moistValue by viewModel.moistValue.collectAsState()
    val lightValue by viewModel.lightValue.collectAsState()


    val tempHistory by viewModel.tempHistory.collectAsState()
    val moistHistory by viewModel.moistHistory.collectAsState()
    val lightHistory by viewModel.lightHistory.collectAsState()
    val isWatering by viewModel.isWatering.collectAsState()
    val isDevLock by viewModel.devMode.collectAsState()
    val isConnect by viewModel.isMqttConnected.collectAsState()
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = 30.dp, horizontal = 16.dp)
    ) {
        item {
            MqttStatus(isConnect)
            SmartWateringDashboard(
                moistValue,
                tempValue,
                lightValue,
                moistHistory,
                lightHistory,
                tempHistory
            )
            WaterControl(
                devMode = isDevLock,
                waterPumpStatus = isWatering,
                onWaterClick = { checked -> viewModel.checkWatering(checked) },
                onLockChange = { isOn -> viewModel.checkGodMode(isOn) }
            )
            SensorThresholdSettings(isDevLock = isDevLock) { moist, light, temp ->
                viewModel.setThresholdValue(moist, temp, light)
            }

        }
    }
}


