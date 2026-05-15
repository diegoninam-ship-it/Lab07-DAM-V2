package com.gymtracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import com.gymtracker.navigation.Rutas
import com.gymtracker.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(navController: NavController, usuarioDao: UsuarioDao) {

    // ── Estado de los campos ───────────────────────────────────────────────────
    var nombreUsuario   by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading       by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(GymBackground, GymSecondary, GymSurface)
                    )
                )
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // ── Logo ───────────────────────────────────────────────────────
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = GymAccent,
                    modifier = Modifier.size(72.dp)
                )
                Text(
                    text = "GymTracker Pro",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GymOnPrimary
                )
                Text(
                    text = "Inicia sesión para continuar",
                    fontSize = 14.sp,
                    color = GymSubtext
                )

                Spacer(modifier = Modifier.height(8.dp))

                // ── Campo usuario ──────────────────────────────────────────────
                OutlinedTextField(
                    value = nombreUsuario,
                    onValueChange = { nombreUsuario = it },
                    label = { Text("Usuario") },
                    leadingIcon = {
                        Icon(Icons.Default.Person, contentDescription = null, tint = GymAccent)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = GymAccent,
                        unfocusedBorderColor = GymDivider,
                        focusedLabelColor    = GymAccent,
                        cursorColor          = GymAccent,
                        focusedTextColor     = GymOnSurface,
                        unfocusedTextColor   = GymOnSurface
                    ),
                    singleLine = true
                )

                // ── Campo contraseña ───────────────────────────────────────────
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = GymAccent)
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
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = GymAccent,
                        unfocusedBorderColor = GymDivider,
                        focusedLabelColor    = GymAccent,
                        cursorColor          = GymAccent,
                        focusedTextColor     = GymOnSurface,
                        unfocusedTextColor   = GymOnSurface
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(4.dp))

                // ── Botón iniciar sesión ───────────────────────────────────────
                Button(
                    onClick = {
                        if (nombreUsuario.isBlank() || password.isBlank()) {
                            scope.launch {
                                snackbarHostState.showSnackbar("Completa todos los campos")
                            }
                            return@Button
                        }
                        isLoading = true
                        scope.launch {
                            val usuario = usuarioDao.buscarPorCredenciales(
                                nombreUsuario.trim(),
                                password.trim()
                            )
                            isLoading = false
                            if (usuario != null) {
                                navController.navigate(Rutas.MenuPrincipal.crear(usuario.id)) {
                                    popUpTo(Rutas.Login.ruta) { inclusive = true }
                                }
                            } else {
                                snackbarHostState.showSnackbar("Usuario o contraseña incorrectos")
                            }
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
                            text = "Iniciar Sesión",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }

                // ── Link a Registro ────────────────────────────────────────────
                TextButton(
                    onClick = { navController.navigate(Rutas.Registro.ruta) }
                ) {
                    Text(
                        text = "¿No tienes cuenta? Regístrate",
                        color = GymAccentLight,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}