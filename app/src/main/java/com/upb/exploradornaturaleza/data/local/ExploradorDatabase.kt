package com.upb.exploradornaturaleza.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [RazaFavoritaEntity::class, DatoGatoCacheEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ExploradorDatabase : RoomDatabase() {

    abstract fun razaFavoritaDao(): RazaFavoritaDao
    abstract fun datoGatoCacheDao(): DatoGatoCacheDao

    companion object {
        @Volatile
        private var instancia: ExploradorDatabase? = null

        fun obtener(context: Context): ExploradorDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    ExploradorDatabase::class.java,
                    "explorador.db"
                ).build().also { instancia = it }
            }
    }
}
