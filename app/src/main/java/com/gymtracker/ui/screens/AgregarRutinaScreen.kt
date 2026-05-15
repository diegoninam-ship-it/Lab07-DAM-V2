package com.gymtracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.gymtracker.data.dao.RutinaDao
import com.gymtracker.data.model.Rutina
import com.gymtracker.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarRutinaScreen(
    navController: NavController,
    usuarioId: Int,
    rutinaDao: RutinaDao
) {
    // ── Estado de los campos ───────────────────────────────────────────────────
    var ejercicio     by remember { mutableStateOf("") }
    var grupoMuscular by remember { mutableStateOf("") }
    var series        by remember { mutableStateOf("") }
    var repeticiones  by remember { mutableStateOf("") }
    var pesoKg        by remember { mutableStateOf("") }
    var isLoading     by remember { mutableStateOf(false) }
    var expanded      by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // ── Opciones del dropdown ──────────────────────────────────────────────────
    val gruposMusculares = listOf(
        "Pecho", "Espalda", "Piernas",
        "Hombros", "Bíceps", "Tríceps",
        "Abdomen", "Glúteos"
    )

    // ── Estilos reutilizables ──────────────────────────────────────────────────
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor   = GymAccent,
        unfocusedBorderColor = GymDivider,
        focusedLabelColor    = GymAccent,
        cursorColor          = GymAccent,
        focusedTextColor     = GymOnSurface,
        unfocusedTextColor   = GymOnSurface
    )
    val fieldShape = RoundedCornerShape(12.dp)

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text("Nueva Rutina", fontWeight = FontWeight.Bold)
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // ── Encabezado ─────────────────────────────────────────────────
                Text(
                    text = "Registra tu ejercicio",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = GymOnSurface
                )
                Text(
                    text = "Completa los datos del ejercicio",
                    color = GymSubtext,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(4.dp))

                // ── Campo ejercicio ────────────────────────────────────────────
                OutlinedTextField(
                    value = ejercicio,
                    onValueChange = { ejercicio = it },
                    label = { Text("Ejercicio") },
                    leadingIcon = {
                        Icon(Icons.Default.FitnessCenter, null, tint = GymAccent)
                    },
                    placeholder = {
                        Text("Ej: Press banca", color = GymSubtext)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = fieldShape,
                    colors = fieldColors,
                    singleLine = true
                )

                // ── Dropdown grupo muscular ────────────────────────────────────
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = grupoMuscular,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Grupo muscular") },
                        leadingIcon = {
                            Icon(Icons.Default.Accessibility, null, tint = GymAccent)
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = fieldShape,
                        colors = fieldColors
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        containerColor = GymCard
                    ) {
                        gruposMusculares.forEach { grupo ->
                            DropdownMenuItem(
                                text = {
                                    Text(grupo, color = GymOnSurface)
                                },
                                onClick = {
                                    grupoMuscular = grupo
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                // ── Series y Repeticiones en fila ──────────────────────────────
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = series,
                        onValueChange = { series = it.filter { c -> c.isDigit() } },
                        label = { Text("Series") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.weight(1f),
                        shape = fieldShape,
                        colors = fieldColors,
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = repeticiones,
                        onValueChange = { repeticiones = it.filter { c -> c.isDigit() } },
                        label = { Text("Repeticiones") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.weight(1f),
                        shape = fieldShape,
                        colors = fieldColors,
                        singleLine = true
                    )
                }

                // ── Peso ───────────────────────────────────────────────────────
                OutlinedTextField(
                    value = pesoKg,
                    onValueChange = { pesoKg = it },
                    label = { Text("Peso (kg)") },
                    leadingIcon = {
                        Icon(Icons.Default.MonitorWeight, null, tint = GymAccent)
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = fieldShape,
                    colors = fieldColors,
                    singleLine = true
                )

                Spacer(Modifier.height(8.dp))

                // ── Botón guardar ──────────────────────────────────────────────
                Button(
                    onClick = {
                        // Validación: campos vacíos
                        if (ejercicio.isBlank() || grupoMuscular.isBlank() ||
                            series.isBlank() || repeticiones.isBlank() || pesoKg.isBlank()
                        ) {
                            scope.launch {
                                snackbarHostState.showSnackbar("Completa todos los campos")
                            }
                            return@Button
                        }
                        // Insertar en la BD
                        isLoading = true
                        scope.launch {
                            val fecha = SimpleDateFormat(
                                "yyyy-MM-dd",
                                Locale.getDefault()
                            ).format(Date())

                            val rutina = Rutina(
                                usuarioId    = usuarioId,
                                ejercicio    = ejercicio.trim(),
                                grupoMuscular = grupoMuscular,
                                series       = series.toIntOrNull() ?: 0,
                                repeticiones = repeticiones.toIntOrNull() ?: 0,
                                pesoKg       = pesoKg.toDoubleOrNull() ?: 0.0,
                                fecha        = fecha
                            )
                            rutinaDao.insertar(rutina)
                            isLoading = false
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GymAccent),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = GymOnPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Text(
                            text = "Guardar Rutina",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}