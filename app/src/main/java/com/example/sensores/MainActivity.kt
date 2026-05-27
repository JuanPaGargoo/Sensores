package com.example.sensores

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sensores.ui.theme.NavyDeep
import com.example.sensores.ui.theme.SensorAmber
import com.example.sensores.ui.theme.SensorCyan
import com.example.sensores.ui.theme.SensorPink
import com.example.sensores.ui.theme.SensorTeal
import com.example.sensores.ui.theme.SensorViolet
import com.example.sensores.ui.theme.SensoresTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SensoresTheme(darkTheme = true) {
                MenuPrincipal()
            }
        }
    }
}

private data class OpcionMenu(
    val titulo: String,
    val icono: ImageVector,
    val colores: List<Color>,
    val destino: Class<*>
)

@Composable
fun MenuPrincipal() {
    val context = LocalContext.current

    val opciones = listOf(
        OpcionMenu(
            "Lista de Sensores",
            Icons.Default.Sensors,
            listOf(SensorCyan, SensorTeal),
            ListaSensoresActivity::class.java
        ),
        OpcionMenu(
            "Acelerómetro",
            Icons.Default.Speed,
            listOf(SensorViolet, SensorPink),
            AcelerometroActivity::class.java
        ),
        OpcionMenu(
            "Geolocalización",
            Icons.Default.LocationOn,
            listOf(SensorAmber, SensorPink),
            LocalizacionActivity::class.java
        )
    )

    PantallaMarca(
        titulo = "Sensores",
        icono = Icons.Default.Sensors
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            opciones.forEach { opcion ->
                TarjetaOpcion(opcion) {
                    context.startActivity(Intent(context, opcion.destino))
                }
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun TarjetaOpcion(opcion: OpcionMenu, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(opcion.colores)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = opcion.icono,
                    contentDescription = null,
                    tint = NavyDeep,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                text = opcion.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
