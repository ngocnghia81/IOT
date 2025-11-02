package com.example.iot_watering

import android.os.Build
import android.util.Log
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppViewModel : ViewModel() {
    private val _tempValue = MutableStateFlow(0f)
    val tempValue: StateFlow<Float> = _tempValue
    private val _moistValue = MutableStateFlow(0f)
    val moistValue: StateFlow<Float> = _moistValue
    private val _lightValue = MutableStateFlow(0f)
    val lightValue: StateFlow<Float> = _lightValue

    private val _tempHistory = MutableStateFlow<List<Float>>(listOf(0f))
    private val _moistHistory = MutableStateFlow<List<Float>>(listOf(0f))
    private val _lightHistory = MutableStateFlow<List<Float>>(listOf(0f))
    val deviceName: String = "${Build.MANUFACTURER} ${Build.MODEL}"

    val tempHistory = _tempHistory.asStateFlow()
    val moistHistory = _moistHistory.asStateFlow()
    val lightHistory = _lightHistory.asStateFlow()

    private val _devMode = MutableStateFlow(true)
    private val _isWatering = MutableStateFlow(false)
    val isWatering = _isWatering
    val devMode = _devMode
    private val _isMqttConnected = MutableStateFlow(false)
    val isMqttConnected = _isMqttConnected

    private val _loginState = MutableStateFlow(false)
    val loginState = _loginState.asStateFlow()

    private val _error = MutableStateFlow(false)
    val error = _error.asStateFlow()
    val isLoading = MutableStateFlow(false)

    private lateinit var mqttManager: MQTT


    private fun setupMQTT(username: String, pass: String) {
        mqttManager = MQTT(username, pass)

        mqttManager.connect(
            onConnect = {
                _loginState.value = true
                updateMqttConnection(true)
                mqttManager.publish("app/keepAlive", deviceName)
                mqttManager.publish("app/watering", "OFF")
                mqttManager.publish("app/DEV_MODE", "ON")
                mqttManager.subscribe("esp/getTemperatureValue")
                mqttManager.subscribe("esp/getMoistValue")
                mqttManager.subscribe("esp/getLightValue")
                mqttManager.subscribe("esp/getWaterPump")
            },
            onMessage = { topic, message ->
                println(message)
                viewModelScope.launch {
                    when (topic) {
                        "esp/getTemperatureValue" -> {
                            _tempValue.value = message.toFloatOrNull() ?: 0f
                            _tempHistory.value += _tempValue.value
                        }

                        "esp/getLightValue" -> {
                            _lightValue.value = message.toFloatOrNull() ?: 0f
                            _lightHistory.value += _lightValue.value

                        }

                        "esp/getMoistValue" -> {
                            _moistValue.value = message.toFloatOrNull() ?: 0f
                            _moistHistory.value += _moistValue.value
                        }

                        "esp/getWaterPump" -> {
                            val value = message.toString();
                            _isWatering.value = if (value == "ON") true else false
                        }

                        "esp/getDevMode" -> {
                            val value = message.toString();
                            _devMode.value = if (value == "ON") true else false
                        }
                    }
                }
            },
            onDisconnect = {
                Log.e("MQTT", "Disconnected — updating state")
                updateMqttConnection(false)
                _loginState.value = false
            },
            onError = {
                _error.value = true
                updateMqttConnection(false)
            }
        )
    }

    private fun enableGodMode() {
        _devMode.value = true
        mqttManager.publish("app/DEV_MODE", "ON")
    }

    private fun disableGodMode() {
        _devMode.value = false
        mqttManager.publish("app/DEV_MODE", "OFF")

    }

    fun checkGodMode(checked: Boolean) {
        if (checked)
            enableGodMode()
        else disableGodMode()
    }

    fun checkWatering(checked: Boolean) {
        val status = if (checked) "ON" else "OFF"
        mqttManager.publish("app/watering", status)
        _isWatering.value = checked
    }

    fun setThresholdValue(moistValue: Float, tempValue: Float, lightValue: Float) {
        mqttManager.publish("app/setMoist", moistValue.toString())
        mqttManager.publish("app/setLight", lightValue.toString())
        mqttManager.publish("app/setTemp", tempValue.toString())

    }

    fun updateMqttConnection(connected: Boolean) {
        _isMqttConnected.value = connected
    }

    fun checkLogin(username: String, password: String) {
        viewModelScope.launch {
            isLoading.value = true
            setupMQTT(username, password)
            if (_loginState.value) {
                _error.value = false
            } else {
                _error.value = true
            }
            isLoading.value = false

        }

        // Nếu bạn muốn dùng để kiểm tra kết nối MQTT thì đổi logic ở đây
        fun checkMqttConnected(isConnected: Boolean) {
            _loginState.value = isConnected
            _error.value = !isConnected
        }
    }
}