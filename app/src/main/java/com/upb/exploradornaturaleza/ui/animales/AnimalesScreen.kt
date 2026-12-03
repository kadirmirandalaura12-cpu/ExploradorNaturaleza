package com.upb.exploradornaturaleza.ui.animales

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
            estado.cargando -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            error != null -> MensajeDeError(
                mensaje = error,
                onReintentar = viewModel::cargar,
                modifier = Modifier.fillMaxSize().padding(padding)
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { Text("Datos curiosos de gatos", style = MaterialTheme.typography.titleMedium) }
                items(estado.datosGato, key = { it.texto }) { dato ->
                    DatoGatoItem(dato)
                }
                item { Text("Razas de perros (${estado.razas.size})", style = MaterialTheme.typography.titleMedium) }
                items(estado.razas, key = { it.nombre }) { raza ->
                    RazaItem(raza = raza)
                }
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
