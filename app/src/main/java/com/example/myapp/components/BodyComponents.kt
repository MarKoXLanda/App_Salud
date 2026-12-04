package com.example.myapp.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp.ui.theme.GrisTexto
import com.example.myapp.ui.theme.RojoCorazon
import com.example.myapp.ui.theme.VerdeClaro
import com.example.myapp.ui.theme.VerdeOscuro
import com.example.myapp.util.Nivel

@Composable
fun MainTitle(title: String) {
    Text(text = title, color = Color.White, fontWeight = FontWeight.Bold)
}

// Barra superior de todas las pantallas (statusBarsPadding por el edge-to-edge)
@Composable
fun Encabezado(titulo: String, subtitulo: String? = null, onBack: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .background(VerdeOscuro)
            .border(2.dp, Color.Black, RectangleShape)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            // Con onBack se muestra flecha de regreso
            MainIconButton(Icons.AutoMirrored.Filled.ArrowBack, onBack)
        } else {
            // Sin onBack se muestra el logo: corazón en círculo blanco
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = RojoCorazon,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
        SpaceW(12.dp)
        Column {
            Text(text = titulo, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
            if (subtitulo != null) {
                Text(text = subtitulo, fontSize = 13.sp, color = VerdeClaro)
            }
        }
    }
}

// Campo numérico con borde negro; muestra el error abajo
@Composable
fun CampoNumero(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label) },
        modifier = modifier,
        singleLine = true,
        shape = RectangleShape,
        isError = error != null,
        supportingText = { if (error != null) Text(text = error) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorContainerColor = Color.White,
            focusedBorderColor = Color.Black,
            unfocusedBorderColor = Color.Black,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black
        )
    )
}

// Diálogo genérico; el botón de cancelar es opcional
@Composable
fun Alert(
    title: String,
    message: String,
    confirmText: String,
    onConfirmClick: () -> Unit,
    onDismissClick: () -> Unit,
    dismissText: String? = null
) {
    AlertDialog(
        onDismissRequest = onDismissClick,
        title = { Text(text = title) },
        text = { Text(text = message) },
        confirmButton = {
            TextButton(onClick = onConfirmClick) { Text(text = confirmText) }
        },
        dismissButton = {
            if (dismissText != null) {
                TextButton(onClick = onDismissClick) { Text(text = dismissText) }
            }
        }
    )
}

// Espacios vertical y horizontal
@Composable
fun SpaceH(size: Dp = 5.dp) {
    Spacer(modifier = Modifier.height(size))
}

@Composable
fun SpaceW(size: Dp = 5.dp) {
    Spacer(modifier = Modifier.width(size))
}

// Aviso que se muestra en el dashboard y en el formulario
@Composable
fun AvisoMedico() {
    Text(
        text = "Esta app es de apoyo y no sustituye el consejo médico. " +
                "Rangos orientativos (AHA / ADA, glucosa en ayunas).",
        fontSize = 11.sp,
        color = GrisTexto,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    )
}

// Pastilla de color con la etiqueta del semáforo
@Composable
fun NivelChip(nivel: Nivel?) {
    val color = nivel?.color ?: Color.Gray
    val texto = nivel?.etiqueta ?: "Sin datos"
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text = texto, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
