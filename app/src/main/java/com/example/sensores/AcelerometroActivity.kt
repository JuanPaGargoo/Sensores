package com.example.sensores

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sensores.ui.theme.DangerRed
import com.example.sensores.ui.theme.SensorAmber
import com.example.sensores.ui.theme.SensorCyan
import com.example.sensores.ui.theme.SensorPink
import com.example.sensores.ui.theme.SensorViolet
import com.example.sensores.ui.theme.SensoresTheme

class AcelerometroActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        val acelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        setContent {
            SensoresTheme(darkTheme = true) {
                PantallaDeAcelerometro(sensorManager, acelerometer) { finish() }
            }
        }
    }
}

// Umbral (en m/s^2) a partir del cual se considera "movimiento brusco".
// En reposo el módulo de aceleración es ~9.81 (gravedad).
private const val UMBRAL_BRUSCO = 16.0
private const val ESCALA_GAUGE = 30.0 // valor máximo representado en el medidor

@Composable
fun PantallaDeAcelerometro(
    sensorManager: SensorManager,
    accelerometer: Sensor?,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var x by remember { mutableStateOf(0.0) }
    var y by remember { mutableStateOf(0.0) }
    var z by remember { mutableStateOf(0.0) }
    var le by remember { mutableStateOf(0.0) }
    var leMax by remember { mutableStateOf(0.0) }
    var sacudidas by remember { mutableStateOf(0) }
    var enMovimiento by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val alarma = AlarmaSacudida(context)
        var ultimaAlarma = 0L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    x = it.values[0].toDouble()
                    y = it.values[1].toDouble()
                    z = it.values[2].toDouble()
                    le = Math.sqrt(x * x + y * y + z * z)
                    if (le > leMax) leMax = le

                    if (le > UMBRAL_BRUSCO) {
                        val ahora = System.currentTimeMillis()
                        if (ahora - ultimaAlarma > 1000) {
                            alarma.disparar()
                            ultimaAlarma = ahora
                            sacudidas++
                        }
                        enMovimiento = true
                    } else {
                        enMovimiento = false
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        accelerometer?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
            alarma.liberar()
        }
    }

    PantallaMarca(
        titulo = "Acelerómetro",
        icono = Icons.Default.Speed,
        onBack = onBack
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // Medidor circular del módulo de aceleración (LE).
            GaugeAceleracion(valor = le, activo = enMovimiento)

            // Fila de estadísticas: máximo y nº de sacudidas.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ChipEstadistica("LE máx", "%.1f".format(leMax), SensorAmber, Modifier.weight(1f))
                ChipEstadistica("Sacudidas", "$sacudidas", SensorPink, Modifier.weight(1f))
            }

            // Barras por eje.
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    BarraEje("X", x, SensorCyan)
                    Spacer(Modifier.height(12.dp))
                    BarraEje("Y", y, SensorViolet)
                    Spacer(Modifier.height(12.dp))
                    BarraEje("Z", z, SensorAmber)
                }
            }

            // Banner de estado.
            BannerEstado(enMovimiento)
        }
    }
}

@Composable
private fun GaugeAceleracion(valor: Double, activo: Boolean) {
    val progreso by animateFloatAsState(
        targetValue = (valor / ESCALA_GAUGE).coerceIn(0.0, 1.0).toFloat(),
        animationSpec = tween(200),
        label = "gauge"
    )
    val colorArco by animateColorAsState(
        targetValue = if (activo) DangerRed else SensorCyan,
        label = "color"
    )
    val track = MaterialTheme.colorScheme.surfaceVariant

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val grosor = 26f
            val inset = grosor / 2 + 4
            val arcoSize = androidx.compose.ui.geometry.Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            // Pista de fondo (arco de 270°).
            drawArc(
                color = track,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcoSize,
                style = Stroke(width = grosor, cap = StrokeCap.Round)
            )
            // Progreso.
            drawArc(
                color = colorArco,
                startAngle = 135f,
                sweepAngle = 270f * progreso,
                useCenter = false,
                topLeft = topLeft,
                size = arcoSize,
                style = Stroke(width = grosor, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "%.1f".format(valor),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "m/s²  ·  LE",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ChipEstadistica(etiqueta: String, valor: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = valor, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = color)
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BarraEje(nombre: String, valor: Double, color: Color) {
    val fraccion by animateFloatAsState(
        targetValue = (Math.abs(valor) / 20.0).coerceIn(0.0, 1.0).toFloat(),
        animationSpec = tween(150),
        label = "barra$nombre"
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = nombre,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.width(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraccion)
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(color)
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = "%6.2f".format(valor),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(64.dp)
        )
    }
}

@Composable
private fun BannerEstado(activo: Boolean) {
    val bg by animateColorAsState(
        targetValue = if (activo) DangerRed else MaterialTheme.colorScheme.surface,
        label = "banner"
    )
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (activo) "¡MOVIMIENTO BRUSCO!" else "En reposo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (activo) Color.White else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Al sacudir: parpadea la linterna y vibra",
                style = MaterialTheme.typography.bodySmall,
                color = if (activo) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ---- Acción ante movimiento brusco: linterna (flash) + vibración ----
private class AlarmaSacudida(context: Context) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val vibrator = obtenerVibrator(context)
    private val handler = Handler(Looper.getMainLooper())

    private val cameraId: String? = cameraManager.cameraIdList.firstOrNull { id ->
        cameraManager.getCameraCharacteristics(id)
            .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
    }

    fun disparar() {
        vibrar()
        parpadear(veces = 3)
    }

    private fun vibrar() {
        if (vibrator?.hasVibrator() != true) return
        val patron = longArrayOf(0, 200, 150, 200, 150, 200)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(patron, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(patron, -1)
        }
    }

    private fun parpadear(veces: Int) {
        val id = cameraId ?: return
        if (veces <= 0) {
            setTorch(id, false)
            return
        }
        setTorch(id, true)
        handler.postDelayed({
            setTorch(id, false)
            handler.postDelayed({ parpadear(veces - 1) }, 150)
        }, 150)
    }

    private fun setTorch(id: String, encendido: Boolean) {
        try {
            cameraManager.setTorchMode(id, encendido)
        } catch (_: Exception) {
        }
    }

    fun liberar() {
        handler.removeCallbacksAndMessages(null)
        cameraId?.let { setTorch(it, false) }
    }

    private fun obtenerVibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
}
