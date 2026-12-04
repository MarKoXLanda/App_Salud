package com.example.myapp.viewModel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.model.Registro
import com.example.myapp.repository.SaludRepository
import com.example.myapp.state.RegistroState
import com.example.myapp.util.hoyUtc
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

// Estado y validación del formulario (Agregar y Editar)
@HiltViewModel
class RegistroViewModel @Inject constructor(private val repository: SaludRepository) : ViewModel() {

    var state by mutableStateOf(RegistroState())
        private set

    // Deja el formulario vacío con la fecha de hoy
    fun limpiar() {
        state = RegistroState()
    }

    // Carga el registro a editar; first() lee una sola vez para no pisar lo que escribe el usuario
    fun getRegistroById(id: Long) {
        viewModelScope.launch {
            val item = repository.getRegistroById(id).first()
            if (item != null) {
                state = RegistroState(
                    id = item.id,
                    fecha = item.fecha,
                    sistolica = item.sistolica.toString(),
                    diastolica = item.diastolica.toString(),
                    oxigeno = item.oxigeno.toString(),
                    glucosa = item.glucosa.toString()
                )
            } else {
                Log.d("Error:", "Registro no encontrado")
            }
        }
    }

    // Cada cambio limpia el error de su campo
    fun onFecha(millis: Long) {
        state = state.copy(fecha = millis, errorFecha = null)
    }

    fun onSistolica(v: String) {
        state = state.copy(sistolica = soloNumeros(v), errorSistolica = null)
    }

    fun onDiastolica(v: String) {
        state = state.copy(diastolica = soloNumeros(v), errorDiastolica = null)
    }

    fun onOxigeno(v: String) {
        state = state.copy(oxigeno = soloNumeros(v), errorOxigeno = null)
    }

    fun onGlucosa(v: String) {
        state = state.copy(glucosa = soloNumeros(v), errorGlucosa = null)
    }

    fun setErrorFecha(msg: String) {
        state = state.copy(errorFecha = msg)
    }

    // Revisa rangos; regresa true si todo está bien
    fun validar(): Boolean {
        val errorSistolica = errorRango(state.sistolica, 70, 250)
        var errorDiastolica = errorRango(state.diastolica, 40, 150)
        // La diastólica (la de abajo) siempre es menor que la sistólica
        if (errorSistolica == null && errorDiastolica == null &&
            state.diastolica.toInt() >= state.sistolica.toInt()
        ) {
            errorDiastolica = "Debe ser menor que la sistólica"
        }
        val errorOxigeno = errorRango(state.oxigeno, 70, 100)
        val errorGlucosa = errorRango(state.glucosa, 20, 600)
        val errorFecha = if (state.fecha > hoyUtc()) "No puedes registrar una fecha futura" else null

        state = state.copy(
            errorFecha = errorFecha,
            errorSistolica = errorSistolica,
            errorDiastolica = errorDiastolica,
            errorOxigeno = errorOxigeno,
            errorGlucosa = errorGlucosa
        )
        return errorFecha == null && errorSistolica == null && errorDiastolica == null &&
                errorOxigeno == null && errorGlucosa == null
    }

    // Convierte el formulario a la entidad (llamar después de validar)
    fun toRegistro(): Registro = Registro(
        id = state.id,
        fecha = state.fecha,
        sistolica = state.sistolica.toInt(),
        diastolica = state.diastolica.toInt(),
        oxigeno = state.oxigeno.toInt(),
        glucosa = state.glucosa.toInt()
    )

    // Solo dígitos y máximo 3
    private fun soloNumeros(v: String) = v.filter { it.isDigit() }.take(3)

    private fun errorRango(texto: String, min: Int, max: Int): String? {
        val numero = texto.toIntOrNull() ?: return "Campo obligatorio"
        return if (numero < min || numero > max) "Debe estar entre $min y $max" else null
    }
}
