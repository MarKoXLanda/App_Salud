package com.example.myapp.OnBoardViews

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapp.data.StoreBoarding
import com.example.myapp.ui.theme.VerdeOscuro
import kotlinx.coroutines.launch

// Botón COMENZAR: solo aparece en la última página
@Composable
fun ButtonFinish(currentPage: Int, pageCount: Int, navController: NavController, store: StoreBoarding) {
    val scope = rememberCoroutineScope()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        if (currentPage == pageCount - 1) {
            Button(
                onClick = {
                    scope.launch {
                        // Primero guarda que ya se vio y DESPUÉS navega
                        store.saveBoarding(true)
                        // popUpTo quita el onboarding del historial (atrás no regresa)
                        navController.navigate("Home") {
                            popUpTo("OnBoarding") { inclusive = true }
                        }
                    }
                },
                shape = RectangleShape,
                border = BorderStroke(2.dp, Color.Black),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdeOscuro,
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "COMENZAR", fontWeight = FontWeight.Bold)
            }
        }
    }
}
