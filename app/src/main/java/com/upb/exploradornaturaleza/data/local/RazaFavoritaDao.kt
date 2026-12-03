package com.upb.exploradornaturaleza.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RazaFavoritaDao {

    @Query("SELECT nombre FROM razas_favoritas ORDER BY agregadoEn DESC")
    fun observarNombres(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(favorito: RazaFavoritaEntity)

    @Query("DELETE FROM razas_favoritas WHERE nombre = :nombre")
    suspend fun eliminarPorNombre(nombre: String)
}
