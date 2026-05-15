package com.gymtracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.gymtracker.navigation.Rutas
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuPrincipalScreen(navController: NavController, usuarioId: Int) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(16.dp))
                Text("Menú de Navegación", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold)
                NavigationDrawerItem(
                    label = { Text("Agregar Rutina") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Rutas.AgregarRutina.crear(usuarioId))
                    },
                    icon = { Icon(Icons.Default.Add, null) }
                )
                NavigationDrawerItem(
                    label = { Text("Mis Rutinas") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Rutas.ListaRutinas.crear(usuarioId))
                    },
                    icon = { Icon(Icons.Default.List, null) }
                )
                NavigationDrawerItem(
                    label = { Text("Mi Perfil") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Rutas.PerfilUsuario.crear(usuarioId))
                    },
                    icon = { Icon(Icons.Default.Person, null) }
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                NavigationDrawerItem(
                    label = { Text("Cerrar Sesión") },
                    selected = false,
                    onClick = {
                        navController.navigate(Rutas.Login.ruta) {
                            popUpTo(Rutas.Login.ruta) { inclusive = true }
                        }
                    },
                    icon = { Icon(Icons.Default.ExitToApp, null) }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("GymTracker Pro") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menú")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(text = "Bienvenido", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                
                Button(
                    onClick = { navController.navigate(Rutas.AgregarRutina.crear(usuarioId)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Agregar Nueva Rutina")
                }

                Button(
                    onClick = { navController.navigate(Rutas.ListaRutinas.crear(usuarioId)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ver Mis Rutinas")
                }

                Button(
                    onClick = { navController.navigate(Rutas.PerfilUsuario.crear(usuarioId)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ver Mi Perfil")
                }
            }
        }
    }
}
