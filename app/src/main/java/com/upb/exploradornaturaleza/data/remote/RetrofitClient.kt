package com.upb.exploradornaturaleza.data.remote

object RetrofitClient {

    private const val URL_OPEN_METEO = "https://api.open-meteo.com/"
    private const val URL_DOG_CEO = "https://dog.ceo/api/"
    private const val URL_CAT_FACTS = "https://catfact.ninja/"

    val openMeteo: OpenMeteoService by lazy {
        FabricaRetrofit.crear(URL_OPEN_METEO).create(OpenMeteoService::class.java)
    }

    val dogCeo: DogCeoService by lazy {
        FabricaRetrofit.crear(URL_DOG_CEO).create(DogCeoService::class.java)
    }

    val catFacts: CatFactsService by lazy {
        FabricaRetrofit.crear(URL_CAT_FACTS).create(CatFactsService::class.java)
    }
}
