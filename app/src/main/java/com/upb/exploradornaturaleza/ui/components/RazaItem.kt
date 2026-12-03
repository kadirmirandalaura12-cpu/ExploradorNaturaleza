package com.upb.exploradornaturaleza.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.upb.exploradornaturaleza.model.Raza

@Composable
fun RazaItem(
    raza: Raza,
    esFavorita: Boolean = false,
    onFavoritoClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = raza.nombre.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (raza.subrazas.isEmpty()) "Sin subrazas" else "Subrazas: ${raza.subrazas.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (onFavoritoClick != null) {
                IconButton(onClick = onFavoritoClick) {
                    Icon(
                        imageVector = if (esFavorita) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (esFavorita) "Quitar de favoritas" else "Agregar a favoritas",
                        tint = if (esFavorita) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
