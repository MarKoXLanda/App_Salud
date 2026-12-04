package com.example.myapp.state

import com.example.myapp.util.hoyUtc

// Estado del formulario: los números se guardan como texto mientras se escriben
data class RegistroState(
    val id: Long = 0,
    val fecha: Long = hoyUtc(),
    val sistolica: String = "",
    val diastolica: String = "",
    val oxigeno: String = "",
    val glucosa: String = "",
    val errorFecha: String? = null,
    val errorSistolica: String? = null,
    val errorDiastolica: String? = null,
    val errorOxigeno: String? = null,
    val errorGlucosa: String? = null
)
