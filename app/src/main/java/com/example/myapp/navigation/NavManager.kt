package com.example.myapp.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapp.OnBoardViews.MainOnBoarding
import com.example.myapp.data.StoreBoarding
import com.example.myapp.ui.theme.VerdeSalud
import com.example.myapp.viewModel.RegistroViewModel
import com.example.myapp.viewModel.SaludViewModel
import com.example.myapp.views.AddView
import com.example.myapp.views.AllView
import com.example.myapp.views.EditView
import com.example.myapp.views.HomeView
import kotlinx.coroutines.flow.first

@Composable
fun NavManager(saludVM: SaludViewModel, registroVM: RegistroViewModel, onListo: () -> Unit) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val dataStore = remember { StoreBoarding(context) }
    // null = todavía estamos leyendo el DataStore
    var inicio by remember { mutableStateOf<String?>(null) }

    // Lee una vez si ya vio el onboarding y avisa para quitar el splash
    LaunchedEffect(Unit) {
        val visto = dataStore.getStoreBoarding.first()
        inicio = if (visto) "Home" else "OnBoarding"
        onListo()
    }

    val destino = inicio
    if (destino == null) {
        // Mientras tanto se ve el splash; esto es solo un fondo verde
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VerdeSalud)
        )
    } else {
        NavHost(navController = navController, startDestination = destino) {
            composable("OnBoarding") {
                MainOnBoarding(navController, dataStore)
            }
            composable("Home") {
                HomeView(navController, saludVM)
            }
            composable("All") {
                AllView(navController, saludVM)
            }
            composable("Add") {
                AddView(navController, saludVM, registroVM)
            }
            composable("Edit/{id}", arguments = listOf(
                navArgument("id") { type = NavType.LongType }
            )) {
                val id = it.arguments?.getLong("id") ?: 0L
                EditView(navController, saludVM, registroVM, id)
            }
        }
    }
}
