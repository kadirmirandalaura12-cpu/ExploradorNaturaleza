package com.upb.exploradornaturaleza.data.remote

import retrofit2.http.GET

interface DogCeoService {

    @GET("breeds/list/all")
    suspend fun obtenerRazas(): RazasResponseDto
}
