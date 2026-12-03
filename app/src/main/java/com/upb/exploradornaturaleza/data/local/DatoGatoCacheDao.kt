package com.upb.exploradornaturaleza.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DatoGatoCacheDao {

    @Query("SELECT * FROM datos_gato_cache ORDER BY longitud ASC")
    fun observarTodos(): Flow<List<DatoGatoCacheEntity>>

    @Query("SELECT COUNT(*) FROM datos_gato_cache")
    suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(datos: List<DatoGatoCacheEntity>)
}
