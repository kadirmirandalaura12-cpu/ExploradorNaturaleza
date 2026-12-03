package com.upb.exploradornaturaleza.data

import com.upb.exploradornaturaleza.data.local.DatoGatoCacheDao
import com.upb.exploradornaturaleza.data.local.RazaFavoritaDao
import com.upb.exploradornaturaleza.data.local.RazaFavoritaEntity
import com.upb.exploradornaturaleza.data.remote.CatFactsDataSource
import com.upb.exploradornaturaleza.data.remote.DogCeoDataSource
import com.upb.exploradornaturaleza.model.DatoGato
import com.upb.exploradornaturaleza.model.Raza
import com.upb.exploradornaturaleza.util.Resultado
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

class AnimalesRepository(
    private val dogCeo: DogCeoDataSource = DogCeoDataSource(),
    private val catFacts: CatFactsDataSource = CatFactsDataSource(),
    private val favoritoDao: RazaFavoritaDao,
    private val cacheDao: DatoGatoCacheDao
) {

    fun observarDatosGato(): Flow<List<DatoGato>> =
        cacheDao.observarTodos().map { entidades -> entidades.map { it.aDatoGato() } }

    suspend fun hayDatosGuardados(): Boolean = cacheDao.contar() > 0

    suspend fun actualizarDatosGato(): Resultado<Int> =
        llamarApi {
            val nuevos = catFacts.obtenerDatos(LIMITE).data.map { it.aDatoGato() }
            cacheDao.insertarTodos(nuevos.map { it.aEntidadCache() })
            nuevos.size
        }

    suspend fun obtenerRazas(): Resultado<List<Raza>> =
        llamarApi {
            val respuesta = dogCeo.obtenerRazas()
            check(respuesta.status == "success") { "Dog CEO respondio con estado ${respuesta.status}" }
            respuesta.aRazas()
        }

    fun observarFavoritos(): Flow<List<String>> = favoritoDao.observarNombres()

    suspend fun agregarFavorito(nombre: String) = favoritoDao.insertar(RazaFavoritaEntity(nombre = nombre))

    suspend fun quitarFavorito(nombre: String) = favoritoDao.eliminarPorNombre(nombre)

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
