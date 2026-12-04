package com.example.myapp.OnBoardViews

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.myapp.R
import com.example.myapp.data.PageData
import com.example.myapp.data.StoreBoarding
import com.example.myapp.ui.theme.FondoSalud

// Onboarding: 3 páginas que solo se ven la primera vez
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainOnBoarding(navController: NavController, store: StoreBoarding) {
    val items = listOf(
        PageData(
            R.drawable.chibi_doctora_documento,
            "Bienvenido a App Salud",
            "Lleva el control diario de tu presión, oxigenación y azúcar en un solo lugar."
        ),
        PageData(
            R.drawable.chibi_doctora_lentes,
            "Registra cada día",
            "Anota lo que marcan tu glucómetro, baumanómetro y oxímetro. La fecha se pone sola, pero puedes cambiarla."
        ),
        PageData(
            R.drawable.chibi_cientifica_rubia,
            "Mira tu progreso",
            "El dashboard calcula tus promedios y te avisa con colores si algo está fuera de rango. Esta app no sustituye la consulta médica."
        )
    )

    // pageCount es una lambda en el Pager de foundation
    val pagerState = rememberPagerState(pageCount = { items.size })

    OnBoardingPager(
        item = items,
        pagerState = pagerState,
        modifier = Modifier
            .fillMaxSize()
            .background(FondoSalud),
        navController = navController,
        store = store
    )
}
