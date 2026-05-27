package com.example.sensores

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sensores.ui.theme.NavyDeep
import com.example.sensores.ui.theme.NavyMid
import com.example.sensores.ui.theme.SensorCyan

// Degradado de fondo de la marca.
val fondoMarca: Brush
    @Composable get() = Brush.verticalGradient(
        listOf(NavyDeep, NavyMid, MaterialTheme.colorScheme.background)
    )

/**
 * Pantalla base con fondo degradado y una cabecera con título, subtítulo,
 * un icono destacado y (opcionalmente) botón de retroceso.
 */
@Composable
fun PantallaMarca(
    titulo: String,
    icono: ImageVector,
    subtitulo: String = "",
    onBack: (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoMarca)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CabeceraMarca(titulo, subtitulo, icono, onBack)
            content(PaddingValues(horizontal = 20.dp, vertical = 12.dp))
        }
    }
}

@Composable
private fun CabeceraMarca(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    onBack: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 20.dp, top = 52.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        } else {
            BadgeIcono(icono)
        }

        Column(modifier = Modifier.padding(start = 14.dp)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitulo.isNotBlank()) {
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun BadgeIcono(icono: ImageVector) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(listOf(SensorCyan, MaterialTheme.colorScheme.tertiary))
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = NavyDeep,
            modifier = Modifier.size(26.dp)
        )
    }
}
