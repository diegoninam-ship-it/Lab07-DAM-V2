package com.gymtracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.gymtracker.navigation.Rutas
import com.gymtracker.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuPrincipalScreen(navController: NavController, usuarioId: Int) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = GymCard) {

                Spacer(Modifier.height(24.dp))

                // ── Cabecera del Drawer ────────────────────────────────────────
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(GymAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = GymOnPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "GymTracker Pro",
                            fontWeight = FontWeight.Bold,
                            color = GymOnSurface,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Usuario ID: $usuarioId",
                            color = GymSubtext,
                            fontSize = 12.sp
                        )
                    }
                }

                HorizontalDivider(
                    color = GymDivider,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                // ── Items del Drawer ───────────────────────────────────────────
                DrawerItem(
                    icon = Icons.Default.AddCircle,
                    label = "Agregar Rutina"
                ) {
                    scope.launch { drawerState.close() }
                    navController.navigate(Rutas.AgregarRutina.crear(usuarioId))
                }

                DrawerItem(
                    icon = Icons.Default.List,
                    label = "Mis Rutinas"
                ) {
                    scope.launch { drawerState.close() }
                    navController.navigate(Rutas.ListaRutinas.crear(usuarioId))
                }

                DrawerItem(
                    icon = Icons.Default.Person,
                    label = "Mi Perfil"
                ) {
                    scope.launch { drawerState.close() }
                    navController.navigate(Rutas.PerfilUsuario.crear(usuarioId))
                }

                HorizontalDivider(
                    color = GymDivider,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                DrawerItem(
                    icon = Icons.Default.Logout,
                    label = "Cerrar Sesión"
                ) {
                    scope.launch { drawerState.close() }
                    navController.navigate(Rutas.Login.ruta) {
                        popUpTo(Rutas.Login.ruta) { inclusive = true }
                    }
                }
            }
        }
    ) {
        // ── Contenido principal ────────────────────────────────────────────────
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text("Dashboard", fontWeight = FontWeight.Bold)
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Abrir menú",
                                tint = GymAccent
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor    = GymCard,
                        titleContentColor = GymOnSurface
                    )
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(GymBackground, GymSecondary))
                    )
                    .padding(padding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // ── Saludo ─────────────────────────────────────────────────
                    Text(
                        text = "¡Bienvenido!",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GymOnSurface
                    )
                    Text(
                        text = "¿Qué harás hoy?",
                        color = GymSubtext,
                        fontSize = 15.sp
                    )

                    Spacer(Modifier.height(4.dp))

                    // ── Tarjetas de acceso rápido ──────────────────────────────
                    DashboardCard(
                        icon     = Icons.Default.AddCircle,
                        titulo   = "Agregar Rutina",
                        subtitulo = "Registra tu entrenamiento de hoy",
                        onClick  = {
                            navController.navigate(Rutas.AgregarRutina.crear(usuarioId))
                        }
                    )

                    DashboardCard(
                        icon     = Icons.Default.FitnessCenter,
                        titulo   = "Mis Rutinas",
                        subtitulo = "Ver, editar o eliminar rutinas",
                        onClick  = {
                            navController.navigate(Rutas.ListaRutinas.crear(usuarioId))
                        }
                    )

                    DashboardCard(
                        icon     = Icons.Default.AccountCircle,
                        titulo   = "Mi Perfil",
                        subtitulo = "Estadísticas y datos personales",
                        onClick  = {
                            navController.navigate(Rutas.PerfilUsuario.crear(usuarioId))
                        }
                    )
                }
            }
        }
    }
}

// ── Composable reutilizable: item del Drawer ───────────────────────────────────
@Composable
private fun DrawerItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = GymAccent,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = label,
            color = GymOnSurface,
            fontSize = 15.sp
        )
    }
}

// ── Composable reutilizable: tarjeta del Dashboard ────────────────────────────
@Composable
private fun DashboardCard(
    icon: ImageVector,
    titulo: String,
    subtitulo: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GymCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ícono con fondo
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GymAccent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = GymAccent,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            // Texto
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    fontWeight = FontWeight.Bold,
                    color = GymOnSurface,
                    fontSize = 16.sp
                )
                Text(
                    text = subtitulo,
                    color = GymSubtext,
                    fontSize = 13.sp
                )
            }
            // Flecha
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = GymSubtext
            )
        }
    }
}