package com.example.myapp.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Tabla "registros": un renglón por día (la fecha es única)
@Entity(tableName = "registros", indices = [Index(value = ["fecha"], unique = true)])
data class Registro(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    // Millis de las 00:00 UTC del día (igual que el DatePicker)
    @ColumnInfo("fecha")
    val fecha: Long,
    @ColumnInfo("sistolica")
    val sistolica: Int,
    @ColumnInfo("diastolica")
    val diastolica: Int,
    @ColumnInfo("oxigeno")
    val oxigeno: Int,
    @ColumnInfo("glucosa")
    val glucosa: Int
)
