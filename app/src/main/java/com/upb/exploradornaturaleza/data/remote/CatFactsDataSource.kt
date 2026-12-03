package com.upb.exploradornaturaleza.data.remote

class CatFactsDataSource(private val api: CatFactsService = RetrofitClient.catFacts) {

    suspend fun obtenerDatos(limite: Int): DatosGatoResponseDto = api.obtenerDatos(limite)
}
