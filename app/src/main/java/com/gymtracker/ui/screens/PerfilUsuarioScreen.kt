package com.gymtracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.gymtracker.data.dao.UsuarioDao
import com.gymtracker.data.model.Usuario
import com.gymtracker.navigation.Rutas
import com.gymtracker.ui.theme.*
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilUsuarioScreen(
    navController: NavController,
    usuarioId: Int,
    usuarioDao: UsuarioDao
) {
    // ── Estado ─────────────────────────────────────────────────────────────────
    var usuario      by remember { mutableStateOf<Usuario?>(null) }
    var totalRutinas by remember { mutableStateOf(0) }
    var volumenTotal by remember { mutableStateOf(0.0) }

    // ── Cargar datos del usuario y estadísticas ────────────────────────────────
    LaunchedEffect(Unit) {
        usuario      = usuarioDao.buscarPorId(usuarioId)
        totalRutinas = usuarioDao.contarRutinas(usuarioId)
        volumenTotal = usuarioDao.sumaVolumenTotal(usuarioId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Mi Perfil", fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = GymAccent)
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
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                Spacer(Modifier.height(8.dp))

                // ── Avatar con iniciales ───────────────────────────────────────
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(GymAccent, GymSurface)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = usuario?.nombreCompleto
                            ?.split(" ")
                            ?.take(2)
                            ?.joinToString("") { it.first().uppercaseChar().toString() }
                            ?: "?",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GymOnPrimary
                    )
                }

                // ── Nombre y usuario ───────────────────────────────────────────
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = usuario?.nombreCompleto ?: "Cargando...",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GymOnSurface
                    )
                    Text(
                        text = "@${usuario?.nombreUsuario ?: ""}",
                        color = GymAccentLight,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // ── Tarjeta de estadísticas ────────────────────────────────────
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape  = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = GymCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Estadísticas",
                            fontWeight = FontWeight.Bold,
                            color = GymOnSurface,
                            fontSize = 16.sp
                        )
                        HorizontalDivider(color = GymDivider)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Total de rutinas
                            StatBox(
                                valor    = "$totalRutinas",
                                etiqueta = "Rutinas",
                                icon     = Icons.Default.FitnessCenter
                            )

                            // Divisor vertical
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(60.dp)
                                    .background(GymDivider)
                            )

                            // Volumen total
                            StatBox(
                                valor    = "${"%.1f".format(volumenTotal)} kg",
                                etiqueta = "Vol. Total",
                                icon     = Icons.Default.MonitorWeight
                            )
                        }
                    }
                }

                // ── Tarjeta de datos personales ────────────────────────────────
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape  = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = GymCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Datos personales",
                            fontWeight = FontWeight.Bold,
                            color = GymOnSurface,
                            fontSize = 16.sp
                        )
                        HorizontalDivider(color = GymDivider)

                        InfoRow(
                            icon  = Icons.Default.Email,
                            label = "Email",
                            value = usuario?.email ?: "-"
                        )
                        InfoRow(
                            icon  = Icons.Default.Cake,
                            label = "Edad",
                            value = "${usuario?.edad ?: "-"} años"
                        )
                        InfoRow(
                            icon  = Icons.Default.CalendarToday,
                            label = "Miembro desde",
                            value = usuario?.fechaRegistro ?: "-"
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                // ── Botón cerrar sesión ────────────────────────────────────────
                Button(
                    onClick = {
                        navController.navigate(Rutas.Login.ruta) {
                            popUpTo(Rutas.Login.ruta) { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape  = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB71C1C)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Cerrar Sesión",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

// ── Composable: caja de estadística ───────────────────────────────────────────
@Composable
private fun StatBox(
    valor: String,
    etiqueta: String,
    icon: ImageVector
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = GymAccent,
            modifier = Modifier.size(26.dp)
        )
        Text(
            text = valor,
            fontWeight = FontWeight.ExtraBold,
            color = GymOnSurface,
            fontSize = 22.sp
        )
        Text(
            text = etiqueta,
            color = GymSubtext,
            fontSize = 12.sp
        )
    }
}

// ── Composable: fila de dato personal ─────────────────────────────────────────
@Composable
private fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    GymAccent.copy(alpha = 0.12f),
                    RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GymAccent,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                text = label,
                color = GymSubtext,
                fontSize = 11.sp
            )
            Text(
                text = value,
                color = GymOnSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}