package com.upb.exploradornaturaleza.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "razas_favoritas")
data class RazaFavoritaEntity(
    @PrimaryKey val nombre: String,
    val agregadoEn: Long = System.currentTimeMillis()
)
