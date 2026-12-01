package com.example.myapplication.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.myapplication.ui.screens.Vista1BusquedaScreen
import com.example.myapplication.ui.screens.Vista2DetalleScreen
import com.example.myapplication.ui.screens.Vista3TuMusicaScreen
import com.example.myapplication.ui.viewmodel.MusicViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Vista1Busqueda : Screen("busqueda", "Explorar", Icons.Default.Search)
    object Vista3TuMusica : Screen("tu_musica", "Tu Música", Icons.Default.PlayArrow)
    object Vista2Detalle : Screen("detalle/{trackId}", "Detalle", Icons.Default.PlayArrow) {
        fun createRoute(trackId: Long) = "detalle/$trackId"
    }
}

@Composable
fun MainAppNavigation(
    viewModel: MusicViewModel = viewModel()
) {
    val navController = rememberNavController()

    val navItems = listOf(
        Screen.Vista1Busqueda,
        Screen.Vista3TuMusica
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            // Mostrar barra inferior solo en pantallas principales
            if (currentRoute == Screen.Vista1Busqueda.route || currentRoute == Screen.Vista3TuMusica.route) {
                NavigationBar {
                    navItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Vista1Busqueda.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Vista1Busqueda.route) {
                Vista1BusquedaScreen(
                    viewModel = viewModel,
                    onTrackSelect = { trackId ->
                        navController.navigate(Screen.Vista2Detalle.createRoute(trackId))
                    }
                )
            }

            composable(Screen.Vista3TuMusica.route) {
                Vista3TuMusicaScreen(
                    viewModel = viewModel,
                    onTrackSelect = { trackId ->
                        navController.navigate(Screen.Vista2Detalle.createRoute(trackId))
                    }
                )
            }

            composable(
                route = Screen.Vista2Detalle.route,
                arguments = listOf(navArgument("trackId") { type = NavType.LongType })
            ) { backStackEntry ->
                val trackId = backStackEntry.arguments?.getLong("trackId") ?: 0L
                Vista2DetalleScreen(
                    trackId = trackId,
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
