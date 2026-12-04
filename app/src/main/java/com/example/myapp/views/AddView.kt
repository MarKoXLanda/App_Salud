package com.example.myapp.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.myapp.components.Alert
import com.example.myapp.components.Encabezado
import com.example.myapp.components.FormularioRegistro
import com.example.myapp.ui.theme.FondoSalud
import com.example.myapp.util.formatFecha
import com.example.myapp.viewModel.RegistroViewModel
import com.example.myapp.viewModel.SaludViewModel

// Pantalla para agregar un registro nuevo
@Composable
fun AddView(navController: NavController, saludVM: SaludViewModel, registroVM: RegistroViewModel) {
    // rememberSaveable: al girar la pantalla no se borra lo escrito
    var iniciado by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!iniciado) {
            registroVM.limpiar()
            iniciado = true
        }
    }
    // Evita guardar dos veces con doble toque
    var guardando by remember { mutableStateOf(false) }
    // Si no es null, ya existe un registro ese día (id del existente)
    var duplicadoId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        containerColor = FondoSalud,
        topBar = {
            Encabezado(titulo = "Nuevo registro", onBack = { navController.popBackStack() })
        }
    ) {
        Box(modifier = Modifier.padding(it)) {
            FormularioRegistro(registroVM, "Guardar", !guardando) {
                if (registroVM.validar()) {
                    guardando = true
                    saludVM.addRegistro(
                        registroVM.toRegistro(),
                        onGuardado = { navController.popBackStack() },
                        onDuplicado = { id ->
                            guardando = false
                            duplicadoId = id
                        }
                    )
                }
            }
        }
    }

    // Ya había registro ese día: ofrecer editarlo
    duplicadoId?.let { id ->
        Alert(
            title = "Ya registraste ese día",
            message = "Ya existe un registro del ${formatFecha(registroVM.state.fecha)}. ¿Quieres editarlo?",
            confirmText = "Editar",
            onConfirmClick = {
                duplicadoId = null
                // Se quita Add del historial para que "atrás" regrese a la lista
                navController.navigate("Edit/$id") {
                    popUpTo("Add") { inclusive = true }
                }
            },
            onDismissClick = { duplicadoId = null },
            dismissText = "Cancelar"
        )
    }
}
