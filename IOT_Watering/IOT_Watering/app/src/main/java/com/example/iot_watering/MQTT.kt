package com.example.iot_watering

import android.util.Log
import org.eclipse.paho.client.mqttv3.*
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import java.util.*

class MQTT(private val _username: String, private val _password: String) {
    private var mqttClient: MqttClient? = null

    companion object {
        const val BROKER_URL = "ssl://ed9cd6fa55654dd79dd085836f8d9da9.s1.eu.hivemq.cloud:8883"
        val CLIENT_ID = "iot-" + UUID.randomUUID().toString().substring(0, 8)
    }

    fun connect(
        onConnect: () -> Unit = {},
        onMessage: (String, String) -> Unit = { _, _ -> },
        onDisconnect: () -> Unit = {},
        onError: (Throwable) -> Unit = {}
    ) {
        try {
            val persistence = MemoryPersistence()
            mqttClient = MqttClient(BROKER_URL, CLIENT_ID, persistence)

            val options = MqttConnectOptions().apply {
                isCleanSession = true
                connectionTimeout = 10
                keepAliveInterval = 20
                userName = _username
                password = _password.toCharArray()
            }

            mqttClient?.setCallback(object : MqttCallback {
                override fun connectionLost(cause: Throwable) {
                    Log.e("MQTT", "❌ Connection lost: ${cause.message}")
                    onDisconnect()
                }

                override fun messageArrived(topic: String, message: MqttMessage) {
                    val payload = String(message.payload)
                    Log.d("MQTT", "📩 Received: $topic -> $payload")
                    onMessage(topic, payload)
                }

                override fun deliveryComplete(token: IMqttDeliveryToken) {
                    Log.d("MQTT", "✅ Message delivered successfully")
                }
            })

            mqttClient?.connect(options)
            Log.i("MQTT", "✅ Connected to broker as $CLIENT_ID")
            onConnect()

        } catch (e: Exception) {
            Log.e("MQTT", "❌ Connection error: ${e.message}")
            onError(e)
        }
    }

    fun subscribe(topic: String, qos: Int = 0) {
        try {
            mqttClient?.subscribe(topic, qos)
            Log.i("MQTT", "✅ Subscribed to topic: $topic")
        } catch (e: Exception) {
            Log.e("MQTT", "❌ Subscribe error: ${e.message}")
        }
    }

    fun publish(topic: String, message: String, qos: Int = 0, retained: Boolean = false) {
        try {
            val mqttMessage = MqttMessage(message.toByteArray()).apply {
                this.qos = qos
                isRetained = retained
            }
            mqttClient?.publish(topic, mqttMessage)
            Log.d("MQTT", "📤 Published: $topic -> $message")
        } catch (e: Exception) {
            Log.e("MQTT", "❌ Publish error: ${e.message}")
        }
    }

    fun disconnect() {
        try {
            mqttClient?.disconnect()
            Log.i("MQTT", "✅ Disconnected from broker")
        } catch (e: Exception) {
            Log.e("MQTT", "❌ Disconnect error: ${e.message}")
        }
    }

    fun isConnected(): Boolean {
        return mqttClient?.isConnected == true
    }

    fun reconnect(
        onReconnect: () -> Unit = {},
        onError: (Throwable) -> Unit = {}
    ) {
        try {
            if (mqttClient != null && !mqttClient!!.isConnected) {
                Log.w("MQTT", "🔄 Reconnecting to broker...")
                mqttClient?.reconnect()
                onReconnect()
            }
        } catch (e: Exception) {
            Log.e("MQTT", "❌ Reconnect failed: ${e.message}")
            onError(e)
        }
    }
}
