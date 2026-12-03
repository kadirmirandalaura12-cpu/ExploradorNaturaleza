package com.upb.exploradornaturaleza.data.remote

class DogCeoDataSource(private val api: DogCeoService = RetrofitClient.dogCeo) {

    suspend fun obtenerRazas(): RazasResponseDto = api.obtenerRazas()
}
