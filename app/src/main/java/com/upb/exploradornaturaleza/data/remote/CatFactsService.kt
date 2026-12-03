package com.upb.exploradornaturaleza.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface CatFactsService {

    @GET("facts")
    suspend fun obtenerDatos(
        @Query("limit") limite: Int
    ): DatosGatoResponseDto
}
