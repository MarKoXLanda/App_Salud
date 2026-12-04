package com.example.myapp.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.myapp.model.Registro
import kotlinx.coroutines.flow.Flow

@Dao
interface SaludDatabaseDao {
    // Lista completa, el más reciente primero
    @Query("SELECT * FROM registros ORDER BY fecha DESC")
    fun getRegistros(): Flow<List<Registro>>

    // Puede ser null si el registro ya no existe
    @Query("SELECT * FROM registros WHERE id = :id")
    fun getRegistroById(id: Long): Flow<Registro?>

    // Para revisar si ya hay un registro ese día
    @Query("SELECT * FROM registros WHERE fecha = :fecha LIMIT 1")
    suspend fun getRegistroByFecha(fecha: Long): Registro?

    // Promedios calculados por SQL; sin registros regresa null
    @Query("SELECT AVG(glucosa) FROM registros")
    fun getPromedioGlucosa(): Flow<Double?>

    @Query("SELECT AVG(sistolica) FROM registros")
    fun getPromedioSistolica(): Flow<Double?>

    @Query("SELECT AVG(diastolica) FROM registros")
    fun getPromedioDiastolica(): Flow<Double?>

    @Query("SELECT AVG(oxigeno) FROM registros")
    fun getPromedioOxigeno(): Flow<Double?>

    // IGNORE: si la fecha ya existe no reemplaza y regresa -1
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(registro: Registro): Long

    // Regresa cuántas filas cambió (0 si chocó con otra fecha)
    @Update(onConflict = OnConflictStrategy.IGNORE)
    suspend fun update(registro: Registro): Int

    @Delete
    suspend fun delete(registro: Registro)
}
