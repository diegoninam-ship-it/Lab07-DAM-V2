package com.gymtracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.gymtracker.data.dao.UsuarioDao
import com.gymtracker.navigation.Rutas
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(navController: NavController, usuarioDao: UsuarioDao) {
    var nombreUsuario by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "GymTracker Pro",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(text = "Ingrese sus credenciales")

            Spacer(modifier = Modifier.height(32.dp))

            TextField(
                value = nombreUsuario,
                onValueChange = { nombreUsuario = it },
                label = { Text("Usuario") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Person, null) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Lock, null) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (nombreUsuario.isBlank() || password.isBlank()) {
                        scope.launch { snackbarHostState.showSnackbar("Llene los campos") }
                        return@Button
                    }
                    scope.launch {
                        val usuario = usuarioDao.buscarPorCredenciales(nombreUsuario, password)
                        if (usuario != null) {
                            navController.navigate(Rutas.MenuPrincipal.crear(usuario.id))
                        } else {
                            snackbarHostState.showSnackbar("Error de login")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Entrar")
            }

            TextButton(onClick = { navController.navigate(Rutas.Registro.ruta) }) {
                Text("Crear cuenta")
            }
        }
    }
}
