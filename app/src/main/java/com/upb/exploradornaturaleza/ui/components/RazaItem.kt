package com.upb.exploradornaturaleza.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.upb.exploradornaturaleza.model.Raza

@Composable
fun RazaItem(raza: Raza, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = raza.nombre.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (raza.subrazas.isEmpty()) "Sin subrazas" else "Subrazas: ${raza.subrazas.joinToString(", ")}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
