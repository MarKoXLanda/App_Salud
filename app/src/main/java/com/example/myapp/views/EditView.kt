package com.example.myapp.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.myapp.components.Encabezado
import com.example.myapp.components.FormularioRegistro
import com.example.myapp.ui.theme.FondoSalud
import com.example.myapp.viewModel.RegistroViewModel
import com.example.myapp.viewModel.SaludViewModel

// Pantalla para editar un registro existente
@Composable
fun EditView(
    navController: NavController,
    saludVM: SaludViewModel,
    registroVM: RegistroViewModel,
    id: Long
) {
    // Carga los datos del registro en el formulario
    LaunchedEffect(id) {
        registroVM.getRegistroById(id)
    }
    var guardando by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = FondoSalud,
        topBar = {
            Encabezado(titulo = "Editar registro", onBack = { navController.popBackStack() })
        }
    ) {
        Box(modifier = Modifier.padding(it)) {
            FormularioRegistro(registroVM, "Guardar cambios", !guardando) {
                if (registroVM.validar()) {
                    guardando = true
                    saludVM.updateRegistro(
                        registroVM.toRegistro(),
                        onGuardado = { navController.popBackStack() },
                        onDuplicado = {
                            guardando = false
                            registroVM.setErrorFecha("Ya existe otro registro con esa fecha")
                        }
                    )
                }
            }
        }
    }
}
