package com.upb.exploradornaturaleza.data.remote

data class DatosGatoResponseDto(
    val data: List<DatoGatoDto>
)

data class DatoGatoDto(
    val fact: String,
    val length: Int
)
