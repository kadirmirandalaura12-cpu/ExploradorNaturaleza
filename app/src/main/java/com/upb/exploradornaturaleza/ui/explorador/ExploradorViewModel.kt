package com.upb.exploradornaturaleza.ui.explorador

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upb.exploradornaturaleza.data.ExploradorRepository
import com.upb.exploradornaturaleza.model.Clima
import com.upb.exploradornaturaleza.model.Raza
import com.upb.exploradornaturaleza.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExploradorUiState(
    val cargando: Boolean = true,
    val clima: Clima? = null,
    val razas: List<Raza> = emptyList(),
    val error: String? = null
)

class ExploradorViewModel(
    private val repositorio: ExploradorRepository = ExploradorRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploradorUiState())
    val uiState: StateFlow<ExploradorUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            val clima = repositorio.obtenerClima()
            val razas = repositorio.obtenerRazas()
            when {
                clima is Resultado.Error -> _uiState.update { it.copy(cargando = false, error = clima.mensaje) }
                razas is Resultado.Error -> _uiState.update { it.copy(cargando = false, error = razas.mensaje) }
                clima is Resultado.Exito && razas is Resultado.Exito -> _uiState.update {
                    it.copy(cargando = false, clima = clima.datos, razas = razas.datos)
                }
            }
        }
    }
}
