package com.example.myapp.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp.ui.theme.GrisTexto
import com.example.myapp.ui.theme.VerdeOscuro

// Chibi (PNG con fondo transparente en res/drawable-nodpi), sin animación
@Composable
fun Chibi(@DrawableRes imagen: Int, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(imagen),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

// Chibi con globito de diálogo (para el Home)
@Composable
fun ChibiSaludo(@DrawableRes imagen: Int, titulo: String, mensaje: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Chibi(imagen, Modifier.size(width = 80.dp, height = 110.dp))
        // Globito: caja blanca con borde negro como el resto de la app
        Column(
            modifier = Modifier
                .weight(1f)
                .background(Color.White, RoundedCornerShape(16.dp))
                .border(2.dp, Color.Black, RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Text(text = titulo, fontWeight = FontWeight.Bold, color = VerdeOscuro, fontSize = 16.sp)
            Text(text = mensaje, color = GrisTexto, fontSize = 13.sp)
        }
    }
}
