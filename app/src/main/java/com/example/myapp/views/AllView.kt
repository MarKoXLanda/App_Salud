package com.example.myapp.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapp.R
import com.example.myapp.components.Chibi
import com.example.myapp.components.Encabezado
import com.example.myapp.components.FloatButton
import com.example.myapp.components.RegistroCard
import com.example.myapp.ui.theme.FondoSalud
import com.example.myapp.ui.theme.GrisTexto
import com.example.myapp.util.formatFecha
import com.example.myapp.viewModel.SaludViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import me.saket.swipe.SwipeAction
import me.saket.swipe.SwipeableActionsBox

// Lista de todos los registros (tocar = editar, deslizar = eliminar)
@Composable
fun AllView(navController: NavController, saludVM: SaludViewModel) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = FondoSalud,
        topBar = {
            Encabezado(
                titulo = "Registros",
                subtitulo = "Todos tus días",
                onBack = { navController.popBackStack() }
            )
        },
        floatingActionButton = {
            FloatButton {
                navController.navigate("Add")
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) {
        ContentAllView(it, navController, saludVM, snackbarHostState, scope)
    }
}

@Composable
fun ContentAllView(
    it: PaddingValues,
    navController: NavController,
    saludVM: SaludViewModel,
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope
) {
    val registros by saludVM.registrosList.collectAsState()

    Column(modifier = Modifier.padding(it).fillMaxSize()) {
        if (registros.isEmpty()) {
            // Doctora chibi con su tabla, esperando el primer registro
            Chibi(
                imagen = R.drawable.chibi_doctora_lentes,
                modifier = Modifier
                    .padding(top = 32.dp)
                    .size(180.dp)
                    .align(Alignment.CenterHorizontally)
            )
            Text(
                text = "Aún no hay registros. Toca + para agregar el de hoy.",
                color = GrisTexto,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            )
        } else {
            Text(
                text = "Desliza a la izquierda para eliminar",
                fontSize = 12.sp,
                color = GrisTexto,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
                // key = id para que el swipe no se confunda de renglón
                items(registros, key = { r -> r.id }) { item ->
                    val delete = SwipeAction(
                        icon = rememberVectorPainter(Icons.Default.Delete),
                        background = Color.Red,
                        onSwipe = {
                            saludVM.deleteRegistro(item)
                            // Snackbar con "Deshacer": si lo tocan se vuelve a insertar
                            scope.launch {
                                val resultado = snackbarHostState.showSnackbar(
                                    message = "Registro del ${formatFecha(item.fecha)} eliminado",
                                    actionLabel = "Deshacer",
                                    duration = SnackbarDuration.Short
                                )
                                if (resultado == SnackbarResult.ActionPerformed) {
                                    saludVM.restaurarRegistro(item)
                                }
                            }
                        }
                    )
                    SwipeableActionsBox(
                        endActions = listOf(delete),
                        swipeThreshold = 150.dp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        RegistroCard(item) {
                            navController.navigate("Edit/${item.id}")
                        }
                    }
                }
            }
        }
    }
}
