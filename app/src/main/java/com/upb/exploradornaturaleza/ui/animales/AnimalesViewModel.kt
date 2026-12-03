package com.upb.exploradornaturaleza.ui.animales

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upb.exploradornaturaleza.data.AnimalesRepository
import com.upb.exploradornaturaleza.model.DatoGato
import com.upb.exploradornaturaleza.model.Raza
import com.upb.exploradornaturaleza.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnimalesUiState(
    val cargando: Boolean = true,
    val datosGato: List<DatoGato> = emptyList(),
    val razas: List<Raza> = emptyList(),
    val error: String? = null
)

class AnimalesViewModel(
    private val repositorio: AnimalesRepository = AnimalesRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnimalesUiState())
    val uiState: StateFlow<AnimalesUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            val datos = repositorio.obtenerDatosGato()
            val razas = repositorio.obtenerRazas()
            when {
                datos is Resultado.Error -> _uiState.update { it.copy(cargando = false, error = datos.mensaje) }
                razas is Resultado.Error -> _uiState.update { it.copy(cargando = false, error = razas.mensaje) }
                datos is Resultado.Exito && razas is Resultado.Exito -> _uiState.update {
                    it.copy(cargando = false, datosGato = datos.datos, razas = razas.datos)
                }
            }
        }
    }
}
