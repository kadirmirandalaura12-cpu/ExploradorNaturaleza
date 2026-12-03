package com.upb.exploradornaturaleza.ui.animales

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upb.exploradornaturaleza.model.DatoGato
import com.upb.exploradornaturaleza.ui.components.MensajeDeError
import com.upb.exploradornaturaleza.ui.components.RazaItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalesScreen(
    onVolver: () -> Unit,
    viewModel: AnimalesViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()
    val error = estado.error
    val sinNadaGuardado = estado.datosGato.isEmpty() && estado.favoritos.isEmpty()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Animales") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        when {
            estado.cargando && sinNadaGuardado -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            error != null && sinNadaGuardado -> MensajeDeError(
                mensaje = error,
                onReintentar = viewModel::cargar,
                modifier = Modifier.fillMaxSize().padding(padding)
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (error != null) {
                    item { MensajeDeError(mensaje = error, onReintentar = viewModel::cargar, modifier = Modifier.fillMaxWidth()) }
                }

                item { Text("Mis razas favoritas (${estado.favoritos.size})", style = MaterialTheme.typography.titleMedium) }
                if (estado.favoritos.isEmpty()) {
                    item { Text("Aún no tienes razas favoritas. Toca un corazón en la lista de razas.") }
                }
                items(estado.favoritos, key = { "favorita-$it" }) { nombre ->
                    FavoritaItem(nombre = nombre, onQuitar = { viewModel.alternarFavorito(nombre) })
                }

                item { Text("Datos curiosos de gatos (${estado.datosGato.size})", style = MaterialTheme.typography.titleMedium) }
                items(estado.datosGato, key = { "dato-${it.texto}" }) { dato ->
                    DatoGatoItem(dato)
                }

                item { Text("Razas de perros (${estado.razas.size})", style = MaterialTheme.typography.titleMedium) }
                if (estado.razas.isEmpty() && !estado.cargando) {
                    item { Text("La lista de razas necesita internet.") }
                }
                items(estado.razas, key = { "raza-${it.nombre}" }) { raza ->
                    RazaItem(
                        raza = raza,
                        esFavorita = raza.nombre in estado.favoritos,
                        onFavoritoClick = { viewModel.alternarFavorito(raza.nombre) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoritaItem(nombre: String, onQuitar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = nombre.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onQuitar) {
                Icon(Icons.Default.Favorite, contentDescription = "Quitar de favoritas", tint = Color(0xFFE53935))
            }
        }
    }
}

@Composable
private fun DatoGatoItem(dato: DatoGato) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(dato.texto)
            Text("${dato.longitud} caracteres", style = MaterialTheme.typography.bodySmall)
        }
    }
}
