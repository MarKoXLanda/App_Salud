package com.example.myapp.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp.ui.theme.VerdeOscuro
import com.example.myapp.util.formatFecha
import com.example.myapp.viewModel.RegistroViewModel

// Formulario compartido por AddView y EditView
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioRegistro(
    registroVM: RegistroViewModel,
    textoBoton: String,
    habilitado: Boolean,
    onGuardar: () -> Unit
) {
    val state = registroVM.state
    var showFecha by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding() // deja espacio al teclado
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // 1) Selector de fecha (abre el DatePicker)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(2.dp, Color.Black, RectangleShape)
                .clickable { showFecha = true }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.CalendarMonth,
                contentDescription = "Elegir fecha",
                tint = VerdeOscuro
            )
            SpaceW(8.dp)
            Text(text = "Fecha: ${formatFecha(state.fecha)}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        if (state.errorFecha != null) {
            Text(text = state.errorFecha, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }
        SpaceH(16.dp)

        // 2) Presión: sistólica / diastólica lado a lado
        Text(text = "Presión arterial (mmHg)", fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth()) {
            CampoNumero(
                value = state.sistolica,
                onValueChange = { registroVM.onSistolica(it) },
                label = "Sistólica",
                error = state.errorSistolica,
                modifier = Modifier.weight(1f)
            )
            SpaceW(8.dp)
            CampoNumero(
                value = state.diastolica,
                onValueChange = { registroVM.onDiastolica(it) },
                label = "Diastólica",
                error = state.errorDiastolica,
                modifier = Modifier.weight(1f)
            )
        }
        SpaceH(8.dp)

        // 3) Oxigenación
        CampoNumero(
            value = state.oxigeno,
            onValueChange = { registroVM.onOxigeno(it) },
            label = "Oxigenación SpO2 (%)",
            error = state.errorOxigeno
        )
        SpaceH(8.dp)

        // 4) Glucosa
        CampoNumero(
            value = state.glucosa,
            onValueChange = { registroVM.onGlucosa(it) },
            label = "Azúcar en ayunas (mg/dL)",
            error = state.errorGlucosa
        )
        SpaceH(16.dp)

        // 5) Guardar (se deshabilita mientras guarda)
        Boton(texto = textoBoton, enabled = habilitado, onClick = onGuardar)

        // 6) Aviso
        AvisoMedico()
    }

    // Diálogo del calendario; el estado se crea solo cuando se abre
    if (showFecha) {
        val dpState = rememberDatePickerState(initialSelectedDateMillis = state.fecha)
        DatePickerDialog(
            onDismissRequest = { showFecha = false },
            confirmButton = {
                TextButton(onClick = {
                    dpState.selectedDateMillis?.let { registroVM.onFecha(it) }
                    showFecha = false
                }) { Text(text = "Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showFecha = false }) { Text(text = "Cancelar") }
            }
        ) {
            DatePicker(state = dpState)
        }
    }
}
