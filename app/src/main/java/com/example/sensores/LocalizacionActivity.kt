package com.example.sensores

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.sensores.ui.theme.NavyDeep
import com.example.sensores.ui.theme.SensorAmber
import com.example.sensores.ui.theme.SensorCyan
import com.example.sensores.ui.theme.SensoresTheme
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

class LocalizacionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SensoresTheme(darkTheme = true) {
                Localizacion { finish() }
            }
        }
    }
}

@Composable
fun Localizacion(onBack: () -> Unit) {
    val context = LocalContext.current

    var ubicacion by remember { mutableStateOf<Location?>(null) }
    var mensaje by remember { mutableStateOf("Aún no has obtenido tu ubicación.") }
    var cargando by remember { mutableStateOf(false) }

    fun pedirUbicacion() {
        cargando = true
        obtenerUbicacionActual(context, { loc ->
            ubicacion = loc
            mensaje = "Ubicación obtenida con éxito."
            cargando = false
        }, { err ->
            mensaje = err
            cargando = false
        })
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            pedirUbicacion()
        } else {
            mensaje = "Permiso de ubicación denegado por el usuario."
            cargando = false
        }
    }

    fun onObtenerClick() {
        cargando = true
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            pedirUbicacion()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    PantallaMarca(
        titulo = "Geolocalización",
        icono = Icons.Default.LocationOn,
        onBack = onBack
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Zona del mapa.
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val loc = ubicacion
                if (loc != null) {
                    // Recreamos el WebView solo cuando cambian las coordenadas.
                    key(loc.latitude, loc.longitude) {
                        MapaOpenStreetMap(loc.latitude, loc.longitude)
                    }
                } else {
                    MapaPlaceholder()
                }
            }

            Spacer(Modifier.height(16.dp))

            // Tarjeta de coordenadas.
            TarjetaCoordenadas(ubicacion, mensaje)

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = { onObtenerClick() },
                enabled = !cargando,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SensorCyan, contentColor = NavyDeep),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (cargando) {
                    CircularProgressIndicator(color = NavyDeep, modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                } else {
                    Icon(Icons.Default.MyLocation, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text("Obtener mi ubicación", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MapaPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.LocationOn,
                contentDescription = null,
                tint = SensorCyan,
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "El mapa aparecerá aquí",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
            Text(
                "Pulsa «Obtener mi ubicación»",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun TarjetaCoordenadas(ubicacion: Location?, mensaje: String) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = null, tint = SensorAmber)
            }
            Column(modifier = Modifier.padding(start = 14.dp)) {
                if (ubicacion != null) {
                    Text(
                        "Lat: %.5f".format(ubicacion.latitude),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Lon: %.5f".format(ubicacion.longitude),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Precisión: ±%.0f m".format(ubicacion.accuracy),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        mensaje,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// WebView que muestra un mapa de OpenStreetMap (Leaflet) centrado en las coordenadas.
// Solo necesita lat/lon; las teselas son gratuitas y no requieren API key.
@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun MapaOpenStreetMap(lat: Double, lon: Double) {
    val html = remember(lat, lon) { construirHtmlMapa(lat, lon) }
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                setBackgroundColor(android.graphics.Color.parseColor("#16293F"))
                loadDataWithBaseURL(
                    "https://maps.app",
                    html,
                    "text/html",
                    "utf-8",
                    null
                )
            }
        }
    )
}

private fun construirHtmlMapa(lat: Double, lon: Double): String = """
<!DOCTYPE html>
<html>
<head>
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.css"/>
  <script src="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.js"></script>
  <style> html, body, #map { height: 100%; margin: 0; padding: 0; background:#16293F; } </style>
</head>
<body>
  <div id="map"></div>
  <script>
    var map = L.map('map', { zoomControl: true }).setView([$lat, $lon], 16);
    // Teselas de CARTO (gratuitas, sin API key). Si fallaran, se usa OSM como respaldo.
    var capa = L.tileLayer('https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}.png', {
      maxZoom: 19,
      subdomains: 'abcd',
      attribution: '© OpenStreetMap, © CARTO'
    });
    capa.on('tileerror', function () {
      L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19 }).addTo(map);
    });
    capa.addTo(map);
    L.marker([$lat, $lon]).addTo(map).bindPopup('Estás aquí').openPopup();
  </script>
</body>
</html>
""".trimIndent()

// Lógica de geolocalización con alta precisión.
@SuppressLint("MissingPermission")
private fun obtenerUbicacionActual(
    context: Context,
    onSuccess: (Location) -> Unit,
    onError: (String) -> Unit
) {
    val cliente = LocationServices.getFusedLocationProviderClient(context)
    val cancellationTokenSource = CancellationTokenSource()
    cliente.getCurrentLocation(
        Priority.PRIORITY_HIGH_ACCURACY,
        cancellationTokenSource.token
    ).addOnSuccessListener { location: Location? ->
        if (location != null) {
            onSuccess(location)
        } else {
            onError("No se pudo obtener la localización. Asegúrate de tener el GPS encendido.")
        }
    }.addOnFailureListener { exception ->
        onError("Error del sensor: ${exception.localizedMessage}")
    }
}
