package com.example.myapp.OnBoardViews

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myapp.ui.theme.VerdeSalud

// Puntitos que indican en qué página vamos
@Composable
fun Pageindicator(size: Int, currentPage: Int) {
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.padding(top = 16.dp)
    ) {
        repeat(size) {
            Indicator(isSelect = it == currentPage)
        }
    }
}

// El punto seleccionado se estira con animación
@Composable
fun Indicator(isSelect: Boolean) {
    val width by animateDpAsState(
        targetValue = if (isSelect) 25.dp else 10.dp,
        label = "indicador"
    )
    Box(
        modifier = Modifier
            .padding(4.dp)
            .height(10.dp)
            .width(width)
            .clip(CircleShape)
            .background(if (isSelect) VerdeSalud else Color.LightGray)
    )
}
