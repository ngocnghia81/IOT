package com.example.iot_watering

import android.util.Log
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.*
import com.example.iot_watering.R

// --------------------- 1️⃣ HEADER ---------------------
@Composable
fun Header(isConnected: Boolean) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "🌿 Smart Watering System",
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = colorScheme.onBackground
        )

    }
}

@Composable
fun MqttStatus(isConnected: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val color = if (isConnected) Color.Green else Color.Red
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (isConnected) "MQTT: Kết nối" else "MQTT: Ngắt kết nối",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}


// --------------------- 2️⃣ CIRCULAR PROGRESS (CẢM BIẾN) ---------------------
@Composable
fun CircularProgressBar(
    percentage: Float,
    txtLabel: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 18.sp,
    radius: Dp = 40.dp,
    color: Color = Color.Green,
    strokeWidth: Dp = 10.dp,
    backgroundColor: Color = Color.DarkGray,
    animationDuration: Int = 1000
) {
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(percentage) {
        animatedProgress.animateTo(
            targetValue = percentage,
            animationSpec = tween(durationMillis = animationDuration)
        )
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(radius * 2f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(radius * 2f)) {
                val halfCircleSweep = 180f

                drawArc(
                    color = backgroundColor,
                    startAngle = 180f,
                    sweepAngle = halfCircleSweep,
                    useCenter = false,
                    style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                )

                val sweepAngle = halfCircleSweep * (animatedProgress.value / 100f)

                val gradientBrush = Brush.linearGradient(
                    colors = listOf(Color.White, color),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f)
                )

                drawArc(
                    brush = gradientBrush,
                    startAngle = 180f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                )
            }

            Text(
                text = "${animatedProgress.value.toInt()}%",
                color = color,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = txtLabel,
            color = color,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun CircularTempProgressBar(
    value: Float,
    txtLabel: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 18.sp,
    radius: Dp = 40.dp,
    color: Color = Color.Green,
    strokeWidth: Dp = 10.dp,
    backgroundColor: Color = Color.DarkGray,
    animationDuration: Int = 1000
) {
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(value) {
        animatedProgress.animateTo(
            targetValue = value,
            animationSpec = tween(durationMillis = animationDuration)
        )
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(radius * 2f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(radius * 2f)) {
                val halfCircleSweep = 180f

                drawArc(
                    color = backgroundColor,
                    startAngle = 180f,
                    sweepAngle = halfCircleSweep,
                    useCenter = false,
                    style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                )

                val sweepAngle = halfCircleSweep * (animatedProgress.value / 100f)

                val gradientBrush = Brush.linearGradient(
                    colors = listOf(Color.White, color),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f)
                )

                drawArc(
                    brush = gradientBrush,
                    startAngle = 180f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                )
            }
            Text(
                text = "${animatedProgress.value.toInt()}°C",
                color = color,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = txtLabel,
            color = color,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

// --------------------- 3️⃣ KHU VỰC ĐIỀU KHIỂN ---------------------
@Composable
fun WaterControl(
    devMode: Boolean,
    waterPumpStatus: Boolean,
    modifier: Modifier = Modifier,
    onWaterClick: (Boolean) -> Unit,
    onLockChange: (Boolean) -> Unit
) {
    var isLocked = devMode
    var isWatering = waterPumpStatus
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        // --- Switch tưới cây ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isWatering) "💧 Đang tưới cây" else "🌿 Không tưới",
                color = if (isWatering) colorScheme.primary else colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Switch(
                checked = isWatering,
                onCheckedChange = { checked ->
                    if (isLocked) {
                        isWatering = checked
                        onWaterClick(checked)
                    }
                },
                enabled = isLocked,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.Green,
                    uncheckedThumbColor = Color.LightGray
                )
            )
        }

        // --- Switch khóa ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (!isLocked) "auto mode" else "dev mode",
                color = if (isLocked) colorScheme.primary else colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Switch(
                checked = isLocked,
                onCheckedChange = { checked ->
                    isLocked = !checked
                    if (isLocked) isWatering = false
                    onLockChange(checked)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.Green,
                    uncheckedThumbColor = Color.LightGray
                )
            )
        }
    }
}

@Composable
fun SensorThresholdSettings(
    isDevLock: Boolean,
    modifier: Modifier = Modifier,
    defaultMoisture: Float = 40f,
    defaultLight: Float = 60f,
    defaultTemp: Float = 35f,
    onSave: (moist: Float, light: Float, temp: Float) -> Unit
) {
    // State cho 3 sensor
    var moistThreshold by remember { mutableStateOf(defaultMoisture) }
    var lightThreshold by remember { mutableStateOf(defaultLight) }
    var tempThreshold by remember { mutableStateOf(defaultTemp) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "⚙️ Cài đặt ngưỡng cảm biến",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        ThresholdSlider(
            label = "Độ ẩm (Moisture)",
            value = moistThreshold,
            color = MaterialTheme.colorScheme.primary,
            onValueChange = { moistThreshold = it },
            range = 0f..100f,
            unit = "%"
        )

        ThresholdSlider(
            label = "Ánh sáng (Light)",
            value = lightThreshold,
            color = MaterialTheme.colorScheme.tertiary,
            onValueChange = { lightThreshold = it },
            range = 0f..100f,
            unit = "%"
        )

        ThresholdSlider(
            label = "Nhiệt độ (Temperature)",
            value = tempThreshold,
            color = MaterialTheme.colorScheme.error,
            onValueChange = { tempThreshold = it },
            range = 0f..50f,
            unit = "°C"
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    // Reset lại ngưỡng mặc định
                    moistThreshold = defaultMoisture
                    lightThreshold = defaultLight
                    tempThreshold = defaultTemp
                },
                shape = MaterialTheme.shapes.medium

            ) {
                Text("Mặc định")
            }

            Button(
                onClick = { onSave(moistThreshold, lightThreshold, tempThreshold) },
                shape = MaterialTheme.shapes.medium,
                enabled = isDevLock
            ) {
                Text("💾 Lưu")
            }
        }
    }
}

// ----------------- Slider riêng cho từng cảm biến -----------------
@Composable
fun ThresholdSlider(
    label: String,
    value: Float,
    color: Color,
    range: ClosedFloatingPointRange<Float>,
    unit: String,
    onValueChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontWeight = FontWeight.Medium)
            Text("${value.toInt()}$unit", color = color, fontWeight = FontWeight.Bold)
        }

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = color,
                activeTrackColor = color
            )
        )
    }
}

// --------------------- 7️⃣ SENSOR CHART ---------------------
@Composable
fun SensorChart(
    moistData: List<Float>,
    lightData: List<Float>,
    tempData: List<Float>,
    modifier: Modifier = Modifier,
    maxPoints: Int = 10
) {
    val dataCount = moistData.size.coerceAtMost(maxPoints)
    val maxValue = (
            listOfNotNull(
                moistData.maxOrNull(),
                lightData.maxOrNull(),
                tempData.maxOrNull()
            ).maxOrNull() ?: 100f
            )

    val ySteps = 5 // chia lưới dọc
    val yStepValue = (maxValue / ySteps)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            "Biểu đồ cảm biến theo thời gian",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Box(
            modifier = Modifier
                .height(250.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val widthStep = size.width / (dataCount - 1)
                val heightRatio = size.height / maxValue

                for (i in 0..ySteps) {
                    val y = size.height - (i * yStepValue * heightRatio)
                    drawLine(
                        color = Color.LightGray.copy(alpha = 0.5f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }

                drawLine(
                    color = Color.Gray,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 2f
                )
                drawLine(
                    color = Color.Gray,
                    start = Offset(0f, 0f),
                    end = Offset(0f, size.height),
                    strokeWidth = 2f
                )

                drawSensorLine(moistData, widthStep, heightRatio, Color.Blue)
                drawSensorLine(lightData, widthStep, heightRatio, Color(0xFFFF9800))
                drawSensorLine(tempData, widthStep, heightRatio, Color.Red)

                for (i in 0..ySteps) {
                    val value = (i * yStepValue).toInt()
                    val y = size.height - (i * yStepValue * heightRatio)
                    drawContext.canvas.nativeCanvas.apply {
                        drawText(
                            "$value",
                            10f,
                            y,
                            android.graphics.Paint().apply {
                                textSize = 26f
                                color = android.graphics.Color.DKGRAY
                            }
                        )
                    }
                }

                // 🕒 Vẽ nhãn trục X
                for (i in 0 until dataCount) {
                    val x = i * widthStep
                    drawContext.canvas.nativeCanvas.apply {
                        drawText(
                            "T${i + 1}",
                            x,
                            size.height + 30f,
                            android.graphics.Paint().apply {
                                textSize = 26f
                                color = android.graphics.Color.DKGRAY
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            LegendItem("Moisture", Color.Blue)
            LegendItem("Light", Color(0xFFFF9800))
            LegendItem("Temperature", Color.Red)
        }
    }
}

// --------------------- Hàm vẽ từng line ---------------------
fun DrawScope.drawSensorLine(
    data: List<Float>,
    widthStep: Float,
    heightRatio: Float,
    color: Color
) {
    if (data.size < 2) return

    val path = Path()
    path.moveTo(0f, size.height - data.first() * heightRatio)

    data.forEachIndexed { i, v ->
        val x = i * widthStep
        val y = size.height - (v * heightRatio)
        path.lineTo(x, y)
    }

    drawPath(
        path = path,
        color = color,
        alpha = 0.8f,
        style = Stroke(
            width = 4f
        )
    )
}

// --------------------- LEGEND ---------------------
@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .padding(end = 4.dp)
                .then(Modifier)
                .background(color, shape = MaterialTheme.shapes.small)
        )
        Text(label, fontSize = 14.sp)
    }
}

@Composable
fun LoginScreen(
    error: Boolean,
    onButtonClick: (String, String) -> Unit,
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Đăng nhập", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        if (error) {
            Spacer(Modifier.height(8.dp))
            Text("Sai tài khoản hoặc mật khẩu", color = Color.Red)
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { onButtonClick(username,password) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Đăng nhập")
        }
    }
}

// --------------------- DASHBOARD TỔNG ---------------------
@Composable
fun SmartWateringDashboard(
    moistValue: Float, tempValue: Float, lightValue: Float, moistList: List<Float>,
    lightList: List<Float>,
    tempList: List<Float>
) {


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Header(isConnected = true)

//        PlantImage()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CircularProgressBar(moistValue, "Moisture", color = Color.Blue)
            CircularProgressBar(
                lightValue, "Light", color = Color(0xFFFF9800)
            )
            CircularTempProgressBar(tempValue, "Temp", color = Color.Red)
        }

        Spacer(modifier = Modifier.height(10.dp))


        SensorChart(
            moistData = moistList,
            lightData = lightList,
            tempData = tempList
        )


    }
}