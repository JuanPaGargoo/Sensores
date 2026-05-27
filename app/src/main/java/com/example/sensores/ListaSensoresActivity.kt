package com.example.sensores

import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sensores.ui.theme.SensorCyan
import com.example.sensores.ui.theme.SensoresTheme

class ListaSensoresActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        val listaSensores = sensorManager.getSensorList(Sensor.TYPE_ALL)

        setContent {
            SensoresTheme(darkTheme = true) {
                Listado(listaSensores) { finish() }
            }
        }
    }
}

@Composable
fun Listado(listaSens: List<Sensor>, onBack: () -> Unit) {
    PantallaMarca(
        titulo = "Lista de Sensores",
        icono = Icons.Default.Sensors,
        onBack = onBack
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                top = 4.dp,
                bottom = 24.dp,
                start = padding.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                end = padding.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr)
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(listaSens) { sensor -> SensorItem(sensor) }
        }
    }
}

@Composable
fun SensorItem(sensor: Sensor) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconoPorTipo(sensor.type),
                    contentDescription = null,
                    tint = SensorCyan,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {
                Text(
                    text = sensor.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = nombreTipo(sensor.type),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Proveedor: ${sensor.vendor}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Icono representativo según la categoría del sensor.
private fun iconoPorTipo(tipo: Int): ImageVector = when (tipo) {
    Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_LINEAR_ACCELERATION -> Icons.Default.Speed
    Sensor.TYPE_GYROSCOPE -> Icons.Default.RotateRight
    Sensor.TYPE_MAGNETIC_FIELD -> Icons.Default.Explore
    Sensor.TYPE_LIGHT -> Icons.Default.Lightbulb
    Sensor.TYPE_PROXIMITY -> Icons.Default.Sensors
    Sensor.TYPE_PRESSURE -> Icons.Default.Compress
    Sensor.TYPE_AMBIENT_TEMPERATURE, Sensor.TYPE_RELATIVE_HUMIDITY -> Icons.Default.Thermostat
    Sensor.TYPE_GRAVITY, Sensor.TYPE_ROTATION_VECTOR -> Icons.Default.Explore
    else -> Icons.Default.Memory
}

// Nombre legible del tipo de sensor (más útil que el número crudo).
private fun nombreTipo(tipo: Int): String = when (tipo) {
    Sensor.TYPE_ACCELEROMETER -> "Acelerómetro"
    Sensor.TYPE_LINEAR_ACCELERATION -> "Aceleración lineal"
    Sensor.TYPE_GYROSCOPE -> "Giroscopio"
    Sensor.TYPE_MAGNETIC_FIELD -> "Campo magnético"
    Sensor.TYPE_LIGHT -> "Luz ambiental"
    Sensor.TYPE_PROXIMITY -> "Proximidad"
    Sensor.TYPE_PRESSURE -> "Presión"
    Sensor.TYPE_AMBIENT_TEMPERATURE -> "Temperatura"
    Sensor.TYPE_RELATIVE_HUMIDITY -> "Humedad relativa"
    Sensor.TYPE_GRAVITY -> "Gravedad"
    Sensor.TYPE_ROTATION_VECTOR -> "Vector de rotación"
    Sensor.TYPE_STEP_COUNTER -> "Podómetro"
    Sensor.TYPE_STEP_DETECTOR -> "Detector de pasos"
    else -> "Tipo $tipo"
}
