package com.gymtracker.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gymtracker.data.database.GymDatabase
import com.gymtracker.ui.screens.LoginScreen
import com.gymtracker.ui.screens.RegistroScreen
import com.gymtracker.ui.screens.MenuPrincipalScreen
import com.gymtracker.ui.screens.AgregarRutinaScreen
import com.gymtracker.ui.screens.ListaRutinasScreen
import com.gymtracker.ui.screens.DetalleRutinaScreen
import com.gymtracker.ui.screens.PerfilUsuarioScreen

sealed class Rutas(val ruta: String) {
    object Login         : Rutas("login")
    object Registro      : Rutas("registro")
    object MenuPrincipal : Rutas("menu/{usuarioId}") {
        fun crear(id: Int) = "menu/$id"
    }
    object AgregarRutina : Rutas("agregar/{usuarioId}") {
        fun crear(id: Int) = "agregar/$id"
    }
    object ListaRutinas  : Rutas("lista/{usuarioId}") {
        fun crear(id: Int) = "lista/$id"
    }
    object DetalleRutina : Rutas("detalle/{rutinaId}/{usuarioId}") {
        fun crear(rutinaId: Int, usuarioId: Int) = "detalle/$rutinaId/$usuarioId"
    }
    object PerfilUsuario : Rutas("perfil/{usuarioId}") {
        fun crear(id: Int) = "perfil/$id"
    }
}

// ── NavHost principal ──────────────────────────────────────────────────────────
@Composable
fun GymNavHost() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val db = GymDatabase.getDatabase(context)
    val usuarioDao = db.usuarioDao()
    val rutinaDao = db.rutinaDao()

    NavHost(
        navController = navController,
        startDestination = Rutas.Login.ruta
    ) {

        composable(Rutas.Login.ruta) {
            LoginScreen(navController = navController, usuarioDao = usuarioDao)
        }

        composable(Rutas.Registro.ruta) {
            RegistroScreen(navController = navController, usuarioDao = usuarioDao)
        }

        composable(
            route = Rutas.MenuPrincipal.ruta,
            arguments = listOf(navArgument("usuarioId") { type = NavType.IntType })
        ) { backStack ->
            val uid = backStack.arguments?.getInt("usuarioId") ?: 0
            MenuPrincipalScreen(navController = navController, usuarioId = uid)
        }

        composable(
            route = Rutas.AgregarRutina.ruta,
            arguments = listOf(navArgument("usuarioId") { type = NavType.IntType })
        ) { backStack ->
            val uid = backStack.arguments?.getInt("usuarioId") ?: 0
            AgregarRutinaScreen(navController = navController, usuarioId = uid, rutinaDao = rutinaDao)
        }

        composable(
            route = Rutas.ListaRutinas.ruta,
            arguments = listOf(navArgument("usuarioId") { type = NavType.IntType })
        ) { backStack ->
            val uid = backStack.arguments?.getInt("usuarioId") ?: 0
            ListaRutinasScreen(navController = navController, usuarioId = uid, rutinaDao = rutinaDao)
        }

        composable(
            route = Rutas.DetalleRutina.ruta,
            arguments = listOf(
                navArgument("rutinaId")  { type = NavType.IntType },
                navArgument("usuarioId") { type = NavType.IntType }
            )
        ) { backStack ->
            val rid = backStack.arguments?.getInt("rutinaId") ?: 0
            val uid = backStack.arguments?.getInt("usuarioId") ?: 0
            DetalleRutinaScreen(
                navController = navController,
                rutinaId = rid,
                usuarioId = uid,
                rutinaDao = rutinaDao
            )
        }

        composable(
            route = Rutas.PerfilUsuario.ruta,
            arguments = listOf(navArgument("usuarioId") { type = NavType.IntType })
        ) { backStack ->
            val uid = backStack.arguments?.getInt("usuarioId") ?: 0
            PerfilUsuarioScreen(
                navController = navController,
                usuarioId = uid,
                usuarioDao = usuarioDao
            )
        }
    }
}