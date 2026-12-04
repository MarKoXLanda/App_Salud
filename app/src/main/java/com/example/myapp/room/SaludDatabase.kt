package com.example.myapp.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.myapp.model.Registro

// Base de datos con una sola tabla: registros
@Database(entities = [Registro::class], version = 1, exportSchema = false)
abstract class SaludDatabase : RoomDatabase() {
    abstract fun saludDao(): SaludDatabaseDao
}
