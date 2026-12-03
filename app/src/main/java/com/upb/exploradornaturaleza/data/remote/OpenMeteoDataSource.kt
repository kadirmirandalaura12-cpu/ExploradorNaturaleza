package com.upb.exploradornaturaleza.data.remote

class OpenMeteoDataSource(private val api: OpenMeteoService = RetrofitClient.openMeteo) {

    suspend fun obtenerClima(): ClimaResponseDto =
        api.obtenerClima(LATITUD, LONGITUD, VARIABLES, ZONA_HORARIA)

    private companion object {
        const val LATITUD = -16.5
        const val LONGITUD = -68.15
        const val VARIABLES = "temperature_2m,relative_humidity_2m,wind_speed_10m"
        const val ZONA_HORARIA = "America/La_Paz"
    }
}
