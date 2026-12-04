package com.example.myapp

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.myapp.navigation.NavManager
import com.example.myapp.ui.theme.MyAppTheme
import com.example.myapp.viewModel.RegistroViewModel
import com.example.myapp.viewModel.SaludViewModel
import dagger.hilt.android.AndroidEntryPoint

// @AndroidEntryPoint: sin esto Hilt no puede crear los ViewModels
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    // El splash se queda mientras esto sea true
    private var mantenerSplash = true

    override fun onCreate(savedInstanceState: Bundle?) {
        // El splash se instala ANTES de super.onCreate
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { mantenerSplash }

        // Barras del sistema transparentes con íconos oscuros
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        val saludVM: SaludViewModel by viewModels()
        val registroVM: RegistroViewModel by viewModels()

        setContent {
            MyAppTheme(darkTheme = false) {
                // onListo se llama cuando ya se leyó el DataStore
                NavManager(saludVM, registroVM, onListo = { mantenerSplash = false })
            }
        }
    }
}
