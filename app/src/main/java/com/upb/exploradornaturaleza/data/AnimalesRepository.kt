package com.upb.exploradornaturaleza.data

import com.upb.exploradornaturaleza.data.remote.CatFactsDataSource
import com.upb.exploradornaturaleza.data.remote.DogCeoDataSource
import com.upb.exploradornaturaleza.model.DatoGato
import com.upb.exploradornaturaleza.model.Raza
import com.upb.exploradornaturaleza.util.Resultado
import java.io.IOException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class AnimalesRepository(
    private val dogCeo: DogCeoDataSource = DogCeoDataSource(),
    private val catFacts: CatFactsDataSource = CatFactsDataSource()
) {

    suspend fun obtenerDatosGato(): Resultado<List<DatoGato>> =
        llamarApi { catFacts.obtenerDatos(LIMITE).data.map { it.aDatoGato() } }

    suspend fun obtenerRazas(): Resultado<List<Raza>> =
        llamarApi {
            val respuesta = dogCeo.obtenerRazas()
            check(respuesta.status == "success") { "Dog CEO respondio con estado ${respuesta.status}" }
            respuesta.aRazas()
        }

    private suspend fun <T> llamarApi(bloque: suspend () -> T): Resultado<T> =
        try {
            Resultado.Exito(bloque())
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            Resultado.Error("El servidor respondió con un error (código ${e.code()}).")
        } catch (e: IOException) {
            Resultado.Error("No hay conexión a internet. Revisa tu red e inténtalo de nuevo.")
        } catch (e: Exception) {
            Resultado.Error("Ocurrió un error inesperado.")
        }

    private companion object {
        const val LIMITE = 10
    }
}
