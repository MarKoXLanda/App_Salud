package com.example.myapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.model.Registro
import com.example.myapp.repository.SaludRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// Lista, promedios y CRUD de registros
@HiltViewModel
class SaludViewModel @Inject constructor(private val repository: SaludRepository) : ViewModel() {

    private val _registrosList = MutableStateFlow<List<Registro>>(emptyList())
    val registrosList = _registrosList.asStateFlow()

    // null = todavía no hay registros (se muestra "--")
    private val _promedioGlucosa = MutableStateFlow<Double?>(null)
    val promedioGlucosa = _promedioGlucosa.asStateFlow()

    private val _promedioSistolica = MutableStateFlow<Double?>(null)
    val promedioSistolica = _promedioSistolica.asStateFlow()

    private val _promedioDiastolica = MutableStateFlow<Double?>(null)
    val promedioDiastolica = _promedioDiastolica.asStateFlow()

    private val _promedioOxigeno = MutableStateFlow<Double?>(null)
    val promedioOxigeno = _promedioOxigeno.asStateFlow()

    init {
        // Cada Flow de Room se escucha siempre: si cambia la BD, cambia la pantalla
        viewModelScope.launch(Dispatchers.IO) {
            repository.getAllRegistros().collect { _registrosList.value = it }
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.getPromedioGlucosa().collect { _promedioGlucosa.value = it }
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.getPromedioSistolica().collect { _promedioSistolica.value = it }
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.getPromedioDiastolica().collect { _promedioDiastolica.value = it }
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.getPromedioOxigeno().collect { _promedioOxigeno.value = it }
        }
    }

    // Guarda solo si no hay otro registro ese día; los callbacks corren al terminar
    fun addRegistro(registro: Registro, onGuardado: () -> Unit, onDuplicado: (Long) -> Unit) {
        viewModelScope.launch {
            val existente = repository.getRegistroByFecha(registro.fecha)
            if (existente != null) {
                onDuplicado(existente.id)
            } else if (repository.addRegistro(registro) != -1L) {
                onGuardado()
            } else {
                // Choque raro (doble toque): se busca el que ya quedó guardado ese día
                repository.getRegistroByFecha(registro.fecha)?.let { onDuplicado(it.id) }
            }
        }
    }

    // Si la nueva fecha ya la tiene OTRO registro, no se guarda
    fun updateRegistro(registro: Registro, onGuardado: () -> Unit, onDuplicado: () -> Unit) {
        viewModelScope.launch {
            val existente = repository.getRegistroByFecha(registro.fecha)
            if (existente != null && existente.id != registro.id) {
                onDuplicado()
            } else if (repository.updateRegistro(registro) > 0) {
                onGuardado()
            } else {
                onDuplicado()
            }
        }
    }

    fun deleteRegistro(registro: Registro) {
        viewModelScope.launch { repository.deleteRegistro(registro) }
    }

    // Para "Deshacer": vuelve a insertar el mismo registro (mismo id)
    fun restaurarRegistro(registro: Registro) {
        viewModelScope.launch { repository.addRegistro(registro) }
    }
}
