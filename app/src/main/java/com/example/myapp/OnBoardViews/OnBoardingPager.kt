package com.example.myapp.OnBoardViews

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapp.components.Chibi
import com.example.myapp.components.SpaceH
import com.example.myapp.data.PageData
import com.example.myapp.data.StoreBoarding
import com.example.myapp.ui.theme.GrisTexto
import com.example.myapp.ui.theme.VerdeOscuro

// Páginas deslizables + indicador + botón final
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnBoardingPager(
    item: List<PageData>,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    navController: NavController,
    store: StoreBoarding
) {
    // safeDrawingPadding: no se encima con barra de estado ni de navegación
    Box(modifier = modifier.safeDrawingPadding()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Chibi de la página
                    Chibi(
                        imagen = item[page].imagen,
                        modifier = Modifier.size(260.dp)
                    )
                    SpaceH(24.dp)
                    Text(
                        text = item[page].title,
                        color = VerdeOscuro,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SpaceH(12.dp)
                    Text(
                        text = item[page].description,
                        color = GrisTexto,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Pageindicator(size = item.size, currentPage = pagerState.currentPage)
            ButtonFinish(
                currentPage = pagerState.currentPage,
                pageCount = item.size,
                navController = navController,
                store = store
            )
        }
    }
}
