package com.example.myapp.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapp.components.AvisoMedico
import com.example.myapp.components.Boton
import com.example.myapp.R
import com.example.myapp.components.BotonCircular
import com.example.myapp.components.ChibiSaludo
import com.example.myapp.components.Encabezado
import com.example.myapp.components.SpaceH
import com.example.myapp.components.TarjetaDashboard
import com.example.myapp.ui.theme.ColorGlucosa
import com.example.myapp.ui.theme.ColorOxigeno
import com.example.myapp.ui.theme.ColorPresion
import com.example.myapp.ui.theme.FondoSalud
import com.example.myapp.ui.theme.GrisTexto
import com.example.myapp.ui.theme.VerdeClaro
import com.example.myapp.ui.theme.VerdeOscuro
import com.example.myapp.util.formatFecha
import com.example.myapp.util.formatPromedio
import com.example.myapp.util.hoyUtc
import com.example.myapp.util.nivelGlucosa
import com.example.myapp.util.nivelOxigeno
import com.example.myapp.util.nivelPresion
import com.example.myapp.viewModel.SaludViewModel

// Pantalla principal: dashboard con los promedios
@Composable
fun HomeView(navController: NavController, saludVM: SaludViewModel) {
    Scaffold(
        containerColor = FondoSalud,
        topBar = {
            Encabezado(titulo = "App Salud", subtitulo = "Tu seguimiento diario")
        },
        floatingActionButton = {
            BotonCircular(Icons.AutoMirrored.Filled.ArrowForward, "Ver registros") {
                navController.navigate("All")
            }
        }
    ) {
        ContentHomeView(it, navController, saludVM)
    }
}

@Composable
fun ContentHomeView(it: PaddingValues, navController: NavController, saludVM: SaludViewModel) {
    // collectAsState: cuando Room cambia, la pantalla se repinta sola
    val registros by saludVM.registrosList.collectAsState()
    val glucosa by saludVM.promedioGlucosa.collectAsState()
    val sistolica by saludVM.promedioSistolica.collectAsState()
    val diastolica by saludVM.promedioDiastolica.collectAsState()
    val oxigeno by saludVM.promedioOxigeno.collectAsState()

    // Últimos 7 en orden viejo -> nuevo para la gráfica
    val ultimos7 = registros.take(7).reversed()
    // Copias locales para poder usar smart cast
    val s = sistolica
    val d = diastolica

    Column(
        modifier = Modifier
            .padding(it)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        // Saludo de la doctora chibi (el mensaje cambia si ya hay registros)
        ChibiSaludo(
            imagen = R.drawable.chibi_doctora_rubia,
            titulo = "¡Hola!",
            mensaje = if (registros.isEmpty())
                "Registra tu presión, oxígeno y azúcar, y yo te muestro tus promedios."
            else
                "Así van tus promedios de ${registros.size} día(s). ¡Sigue así!"
        )
        SpaceH(4.dp)
        Text(text = "Dashboard", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        val ultimo = registros.firstOrNull()?.let { r -> formatFecha(r.fecha) } ?: "--"
        Text(
            text = "Registros: ${registros.size} · Último: $ultimo",
            fontSize = 13.sp,
            color = GrisTexto
        )
        SpaceH(8.dp)

        // Banner si todavía no hay registro de hoy
        if (registros.none { r -> r.fecha == hoyUtc() }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VerdeClaro)
                    .border(2.dp, Color.Black, RectangleShape)
                    .padding(12.dp)
            ) {
                Text(text = "Aún no registras hoy", fontWeight = FontWeight.Bold, color = VerdeOscuro)
                Boton(texto = "Registrar hoy") {
                    navController.navigate("Add")
                }
            }
            SpaceH(8.dp)
        }

        TarjetaDashboard(
            titulo = "Azúcar en sangre",
            icono = Icons.Filled.Bloodtype,
            colorAcento = ColorGlucosa,
            valor = formatPromedio(glucosa),
            unidad = "mg/dL",
            nivel = glucosa?.let(::nivelGlucosa),
            tendencia = ultimos7.map { r -> r.glucosa }
        )
        TarjetaDashboard(
            titulo = "Presión arterial",
            icono = Icons.Filled.MonitorHeart,
            colorAcento = ColorPresion,
            valor = if (s == null || d == null) "--" else "${formatPromedio(s)}/${formatPromedio(d)}",
            unidad = "mmHg",
            nivel = if (s != null && d != null) nivelPresion(s, d) else null,
            // La tendencia de presión usa la sistólica
            tendencia = ultimos7.map { r -> r.sistolica }
        )
        TarjetaDashboard(
            titulo = "Oxigenación (SpO2)",
            icono = Icons.Filled.Air,
            colorAcento = ColorOxigeno,
            valor = formatPromedio(oxigeno),
            unidad = "%",
            nivel = oxigeno?.let(::nivelOxigeno),
            tendencia = ultimos7.map { r -> r.oxigeno }
        )
        AvisoMedico()
        // Espacio para que el botón flotante no tape el aviso
        SpaceH(88.dp)
    }
}
