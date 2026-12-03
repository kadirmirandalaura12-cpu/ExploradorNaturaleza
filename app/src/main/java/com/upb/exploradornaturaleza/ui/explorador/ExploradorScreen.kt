package com.upb.exploradornaturaleza.ui.explorador

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upb.exploradornaturaleza.model.Clima
import com.upb.exploradornaturaleza.ui.components.MensajeDeError
import com.upb.exploradornaturaleza.ui.components.RazaItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploradorScreen(
    onVerAnimales: () -> Unit,
    viewModel: ExploradorViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()
    val error = estado.error
    val clima = estado.clima

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Explorador") },
                actions = { TextButton(onClick = onVerAnimales) { Text("Animales") } }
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
                if (clima != null) {
                    item { TarjetaClima(clima) }
                }
                item {
                    Text("Razas de perros (${estado.razas.size})", style = MaterialTheme.typography.titleMedium)
                }
                if (estado.razas.isEmpty()) {
                    item { Text("No se encontraron razas.") }
                }
                items(estado.razas, key = { it.nombre }) { raza ->
                    RazaItem(raza = raza)
                }
            }
        }
    }
}

@Composable
private fun TarjetaClima(clima: Clima) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Clima actual en La Paz", style = MaterialTheme.typography.titleLarge)
            Text("Temperatura: ${clima.temperatura} °C")
            Text("Humedad: ${clima.humedad} %")
            Text("Viento: ${clima.viento} km/h")
            Text("Hora de la medición: ${clima.hora}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
