package com.upb.exploradornaturaleza.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "datos_gato_cache")
data class DatoGatoCacheEntity(
    @PrimaryKey val texto: String,
    val longitud: Int
)
