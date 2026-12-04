package com.example.myapp.repository

import com.example.myapp.model.Registro
import com.example.myapp.room.SaludDatabaseDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

// Intermediario entre los ViewModels y el Dao
class SaludRepository @Inject constructor(private val saludDatabaseDao: SaludDatabaseDao) {

    suspend fun addRegistro(registro: Registro): Long = saludDatabaseDao.insert(registro)
    suspend fun updateRegistro(registro: Registro): Int = saludDatabaseDao.update(registro)
    suspend fun deleteRegistro(registro: Registro) = saludDatabaseDao.delete(registro)
    suspend fun getRegistroByFecha(fecha: Long): Registro? = saludDatabaseDao.getRegistroByFecha(fecha)

    fun getAllRegistros(): Flow<List<Registro>> =
        saludDatabaseDao.getRegistros().flowOn(Dispatchers.IO)

    fun getRegistroById(id: Long): Flow<Registro?> =
        saludDatabaseDao.getRegistroById(id).flowOn(Dispatchers.IO)

    fun getPromedioGlucosa(): Flow<Double?> =
        saludDatabaseDao.getPromedioGlucosa().flowOn(Dispatchers.IO)

    fun getPromedioSistolica(): Flow<Double?> =
        saludDatabaseDao.getPromedioSistolica().flowOn(Dispatchers.IO)

    fun getPromedioDiastolica(): Flow<Double?> =
        saludDatabaseDao.getPromedioDiastolica().flowOn(Dispatchers.IO)

    fun getPromedioOxigeno(): Flow<Double?> =
        saludDatabaseDao.getPromedioOxigeno().flowOn(Dispatchers.IO)
}
