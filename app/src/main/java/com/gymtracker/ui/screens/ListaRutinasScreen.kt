package com.gymtracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.gymtracker.data.dao.RutinaDao
import com.gymtracker.data.model.Rutina
import com.gymtracker.navigation.Rutas
import com.gymtracker.ui.theme.*
import kotlinx.coroutines.launch
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaRutinasScreen(
    navController: NavController,
    usuarioId: Int,
    rutinaDao: RutinaDao
) {
    // ── Estado ─────────────────────────────────────────────────────────────────
    var rutinas        by remember { mutableStateOf<List<Rutina>>(emptyList()) }
    var rutinaAEliminar by remember { mutableStateOf<Rutina?>(null) }
    val scope          = rememberCoroutineScope()

    // ── Cargar rutinas al entrar a la pantalla ─────────────────────────────────
    LaunchedEffect(Unit) {
        rutinas = rutinaDao.listarPorUsuario(usuarioId)
    }

    // ── Diálogo de confirmación de eliminación ─────────────────────────────────
    rutinaAEliminar?.let { rutina ->
        AlertDialog(
            onDismissRequest = { rutinaAEliminar = null },
            containerColor = GymCard,
            title = {
                Text(
                    text = "Eliminar rutina",
                    color = GymOnSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "¿Deseas eliminar el ejercicio \"${rutina.ejercicio}\"? Esta acción no se puede deshacer.",
                    color = GymSubtext
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            rutinaDao.eliminar(rutina)
                            rutinas = rutinaDao.listarPorUsuario(usuarioId)
                            rutinaAEliminar = null
                        }
                    }
                ) {
                    Text(
                        text = "Eliminar",
                        color = GymAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { rutinaAEliminar = null }) {
                    Text(text = "Cancelar", color = GymSubtext)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Rutinas", fontWeight = FontWeight.Bold) },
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
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate(Rutas.AgregarRutina.crear(usuarioId))
                },
                containerColor = GymAccent,
                contentColor   = GymOnPrimary,
                shape          = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar rutina")
            }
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
            // ── Estado vacío ───────────────────────────────────────────────────
            if (rutinas.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = GymSubtext,
                            modifier = Modifier.size(72.dp)
                        )
                        Text(
                            text = "Aún no tienes rutinas",
                            color = GymSubtext,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Presiona + para agregar una",
                            color = GymSubtext,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                // ── Lista de rutinas ───────────────────────────────────────────
                LazyColumn(
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical   = 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "${rutinas.size} rutina(s) registrada(s)",
                            color = GymSubtext,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(
                                start = 4.dp,
                                bottom = 4.dp
                            )
                        )
                    }
                    items(rutinas) { rutina ->
                        RutinaCard(
                            rutina    = rutina,
                            onEditar  = {
                                navController.navigate(
                                    Rutas.DetalleRutina.crear(rutina.id, usuarioId)
                                )
                            },
                            onEliminar = { rutinaAEliminar = rutina }
                        )
                    }
                    // Espacio al final para que el FAB no tape la última tarjeta
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

// ── Composable: tarjeta de cada rutina ────────────────────────────────────────
@Composable
private fun RutinaCard(
    rutina: Rutina,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(14.dp),
        colors   = CardDefaults.cardColors(containerColor = GymCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Barra de color izquierda
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(64.dp)
                    .background(GymAccent, RoundedCornerShape(2.dp))
            )

            Spacer(Modifier.width(14.dp))

            // Información del ejercicio
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rutina.ejercicio,
                    fontWeight = FontWeight.Bold,
                    color = GymOnSurface,
                    fontSize = 16.sp
                )
                Text(
                    text = rutina.grupoMuscular,
                    color = GymAccentLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(8.dp))

                // Chips de estadísticas
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatChip("${rutina.series} series")
                    StatChip("${rutina.repeticiones} reps")
                    StatChip("${rutina.pesoKg} kg")
                }

                Text(
                    text = rutina.fecha,
                    color = GymSubtext,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            // Botones de acción
            Column {
                IconButton(onClick = onEditar) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = GymAccent
                    )
                }
                IconButton(onClick = onEliminar) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = GymAccentLight
                    )
                }
            }
        }
    }
}

// ── Composable: chip de estadística ───────────────────────────────────────────
@Composable
private fun StatChip(text: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = GymSurface.copy(alpha = 0.6f)
    ) {
        Text(
            text = text,
            color = GymOnSurface,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}