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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.gymtracker.data.dao.UsuarioDao
import com.gymtracker.data.model.Usuario
import com.gymtracker.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(navController: NavController, usuarioDao: UsuarioDao) {
    // ── Estado de los campos ───────────────────────────────────────────────────
    var nombreUsuario   by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var nombreCompleto  by remember { mutableStateOf("") }
    var email           by remember { mutableStateOf("") }
    var edad            by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading       by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // ── Validación de email ────────────────────────────────────────────────────
    fun emailValido(e: String) =
        android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()

    // ── Colores y forma reutilizables ──────────────────────────────────────────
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
                    Text("Crear cuenta", fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = GymAccent
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = GymCard,
                    titleContentColor = GymOnSurface,
                    navigationIconContentColor = GymAccent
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
                    .padding(horizontal = 28.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                // ── Encabezado ─────────────────────────────────────────────────
                Text(
                    text = "Únete a GymTracker Pro",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GymOnSurface
                )
                Text(
                    text = "Completa tus datos para comenzar",
                    color = GymSubtext,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(4.dp))

                // ── Nombre completo ────────────────────────────────────────────
                OutlinedTextField(
                    value = nombreCompleto,
                    onValueChange = { nombreCompleto = it },
                    label = { Text("Nombre completo") },
                    leadingIcon = {
                        Icon(Icons.Default.Badge, null, tint = GymAccent)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = fieldShape,
                    colors = fieldColors,
                    singleLine = true
                )

                // ── Email con validación visual ────────────────────────────────
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    leadingIcon = {
                        Icon(Icons.Default.Email, null, tint = GymAccent)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    shape = fieldShape,
                    colors = fieldColors,
                    singleLine = true,
                    isError = email.isNotEmpty() && !emailValido(email),
                    supportingText = {
                        if (email.isNotEmpty() && !emailValido(email)) {
                            Text(
                                text = "Formato de email inválido",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                )

                // ── Edad ───────────────────────────────────────────────────────
                OutlinedTextField(
                    value = edad,
                    onValueChange = { edad = it.filter { c -> c.isDigit() } },
                    label = { Text("Edad") },
                    leadingIcon = {
                        Icon(Icons.Default.Cake, null, tint = GymAccent)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = fieldShape,
                    colors = fieldColors,
                    singleLine = true
                )

                // ── Nombre de usuario ──────────────────────────────────────────
                OutlinedTextField(
                    value = nombreUsuario,
                    onValueChange = { nombreUsuario = it },
                    label = { Text("Nombre de usuario") },
                    leadingIcon = {
                        Icon(Icons.Default.Person, null, tint = GymAccent)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = fieldShape,
                    colors = fieldColors,
                    singleLine = true
                )

                // ── Contraseña ─────────────────────────────────────────────────
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, null, tint = GymAccent)
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible)
                                    Icons.Default.VisibilityOff
                                else
                                    Icons.Default.Visibility,
                                contentDescription = null,
                                tint = GymSubtext
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible)
                        VisualTransformation.None
                    else
                        PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    shape = fieldShape,
                    colors = fieldColors,
                    singleLine = true
                )

                Spacer(Modifier.height(8.dp))

                // ── Botón registrarse ──────────────────────────────────────────
                Button(
                    onClick = {
                        // Validación 1: campos vacíos
                        if (nombreUsuario.isBlank() || password.isBlank() ||
                            nombreCompleto.isBlank() || email.isBlank() || edad.isBlank()
                        ) {
                            scope.launch {
                                snackbarHostState.showSnackbar("Completa todos los campos")
                            }
                            return@Button
                        }
                        // Validación 2: formato de email
                        if (!emailValido(email)) {
                            scope.launch {
                                snackbarHostState.showSnackbar("El email no es válido")
                            }
                            return@Button
                        }
                        // Validación 3: usuario duplicado + inserción
                        isLoading = true
                        scope.launch {
                            val existe = usuarioDao.buscarPorNombreUsuario(
                                nombreUsuario.trim()
                            )
                            if (existe != null) {
                                snackbarHostState.showSnackbar("Ese nombre de usuario ya existe")
                                isLoading = false
                                return@launch
                            }
                            val fechaHoy = SimpleDateFormat(
                                "yyyy-MM-dd",
                                Locale.getDefault()
                            ).format(Date())

                            val nuevoUsuario = Usuario(
                                nombreUsuario  = nombreUsuario.trim(),
                                password       = password.trim(),
                                nombreCompleto = nombreCompleto.trim(),
                                email          = email.trim(),
                                edad           = edad.toIntOrNull() ?: 0,
                                fechaRegistro  = fechaHoy
                            )
                            usuarioDao.insertar(nuevoUsuario)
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
                            text = "Registrarse",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}