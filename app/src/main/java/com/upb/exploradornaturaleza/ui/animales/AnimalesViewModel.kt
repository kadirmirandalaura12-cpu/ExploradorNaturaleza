package com.upb.exploradornaturaleza.ui.animales

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upb.exploradornaturaleza.data.AnimalesRepository
import com.upb.exploradornaturaleza.data.local.ExploradorDatabase
import com.upb.exploradornaturaleza.model.DatoGato
import com.upb.exploradornaturaleza.model.Raza
import com.upb.exploradornaturaleza.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class EstadoRed(
    val cargando: Boolean = true,
    val error: String? = null,
    val razas: List<Raza> = emptyList()
)

data class AnimalesUiState(
    val cargando: Boolean = true,
    val datosGato: List<DatoGato> = emptyList(),
    val razas: List<Raza> = emptyList(),
    val favoritos: List<String> = emptyList(),
    val error: String? = null
)

class AnimalesViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = AnimalesRepository(
        favoritoDao = ExploradorDatabase.obtener(application).razaFavoritaDao(),
        cacheDao = ExploradorDatabase.obtener(application).datoGatoCacheDao()
    )

    private val _estadoRed = MutableStateFlow(EstadoRed())

    val uiState: StateFlow<AnimalesUiState> = combine(
        repositorio.observarDatosGato(),
        _estadoRed,
        repositorio.observarFavoritos()
    ) { datosGato, red, favoritos ->
        AnimalesUiState(
            cargando = red.cargando,
            datosGato = datosGato,
            razas = red.razas,
            favoritos = favoritos,
            error = red.error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnimalesUiState()
    )

    init {
        cargar()
    }

    fun cargar() {
        _estadoRed.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            var errorDatos: String? = null
            if (!repositorio.hayDatosGuardados()) {
                val resultado = repositorio.actualizarDatosGato()
                if (resultado is Resultado.Error) errorDatos = resultado.mensaje
            }
            when (val razas = repositorio.obtenerRazas()) {
                is Resultado.Exito -> _estadoRed.update {
                    it.copy(cargando = false, razas = razas.datos, error = errorDatos)
                }
                is Resultado.Error -> _estadoRed.update {
                    it.copy(cargando = false, error = razas.mensaje)
                }
            }
        }
    }

    fun alternarFavorito(nombre: String) {
        val esFavorita = nombre in uiState.value.favoritos
        viewModelScope.launch {
            if (esFavorita) repositorio.quitarFavorito(nombre)
            else repositorio.agregarFavorito(nombre)
        }
    }
}
