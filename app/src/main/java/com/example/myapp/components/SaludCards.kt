package com.example.myapp.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp.model.Registro
import com.example.myapp.ui.theme.GrisTexto
import com.example.myapp.util.Nivel
import com.example.myapp.util.formatFecha
import com.example.myapp.util.nivelGlucosa
import com.example.myapp.util.nivelOxigeno
import com.example.myapp.util.nivelPresion

// Tarjeta del dashboard: promedio + semáforo + tendencia
@Composable
fun TarjetaDashboard(
    titulo: String,
    icono: ImageVector,
    colorAcento: Color,
    valor: String,
    unidad: String,
    nivel: Nivel?,
    tendencia: List<Int>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .background(Color.White)
            .border(2.dp, Color.Black, RectangleShape)
            .padding(12.dp)
    ) {
        // Ícono en círculo + título
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colorAcento),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            SpaceW(8.dp)
            Text(text = titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        SpaceH(8.dp)
        // Valor promedio + unidad + chip de nivel a la derecha
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = valor, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            SpaceW(4.dp)
            Text(text = unidad, fontSize = 14.sp, color = GrisTexto)
            Spacer(modifier = Modifier.weight(1f))
            NivelChip(nivel)
        }
        SpaceH(8.dp)
        Sparkline(
            valores = tendencia,
            color = colorAcento,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        )
    }
}

// Mini gráfica de línea dibujada con Canvas (últimos registros)
@Composable
fun Sparkline(valores: List<Int>, color: Color, modifier: Modifier) {
    if (valores.size < 2) {
        Text(text = "Agrega 2 o más registros para ver la tendencia", fontSize = 11.sp, color = GrisTexto)
    } else {
        Canvas(modifier = modifier) {
            val pad = 4.dp.toPx()
            var min = valores.min().toFloat()
            var max = valores.max().toFloat()
            // Si todos son iguales, abrimos el rango para no dividir entre 0
            if (min == max) {
                min -= 1f
                max += 1f
            }
            val w = size.width - 2 * pad
            val h = size.height - 2 * pad
            val n = valores.size
            // Cada valor se convierte a un punto (x, y) dentro del Canvas
            val puntos = valores.mapIndexed { i, v ->
                Offset(
                    x = pad + i * w / (n - 1),
                    y = pad + h - (v - min) / (max - min) * h
                )
            }
            val path = Path()
            puntos.forEachIndexed { i, p ->
                if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            drawPath(path = path, color = color, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            // El último punto (el más reciente) va más grande
            puntos.forEachIndexed { i, p ->
                val radio = if (i == n - 1) 5.dp.toPx() else 3.dp.toPx()
                drawCircle(color = color, radius = radio, center = p)
            }
        }
    }
}

// Renglón de la lista de registros: fecha a la izquierda, lecturas a la derecha
@Composable
fun RegistroCard(registro: Registro, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .border(2.dp, Color.Black, RectangleShape)
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = formatFecha(registro.fecha), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Column(horizontalAlignment = Alignment.End) {
            LecturaRow(
                icono = Icons.Filled.MonitorHeart,
                texto = "${registro.sistolica}/${registro.diastolica} mmHg",
                nivel = nivelPresion(registro.sistolica.toDouble(), registro.diastolica.toDouble())
            )
            LecturaRow(
                icono = Icons.Filled.Air,
                texto = "${registro.oxigeno} %",
                nivel = nivelOxigeno(registro.oxigeno.toDouble())
            )
            LecturaRow(
                icono = Icons.Filled.Bloodtype,
                texto = "${registro.glucosa} mg/dL",
                nivel = nivelGlucosa(registro.glucosa.toDouble())
            )
        }
    }
}

// Una lectura con ícono del color del nivel, ej. "120/80 mmHg · Normal"
@Composable
fun LecturaRow(icono: ImageVector, texto: String, nivel: Nivel) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = nivel.color,
            modifier = Modifier.size(18.dp)
        )
        SpaceW(4.dp)
        Text(text = "$texto · ${nivel.etiqueta}", fontSize = 13.sp)
    }
}
